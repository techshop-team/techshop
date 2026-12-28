using System.Net.Http.Headers;
using System.Net.Http.Json;
using System.Text.Json;
namespace TechShopAdmin;

// Сервисный слой: всё общение с Django REST API
public class ApiClient
{
    private readonly HttpClient http;

    public ApiClient()
    {
        var path = Path.Combine(AppContext.BaseDirectory, "appsettings.json");
        var config = JsonDocument.Parse(File.ReadAllText(path));
        var url = config.RootElement.GetProperty("ApiUrl").GetString();
        http = new HttpClient { BaseAddress = new Uri(url), Timeout = TimeSpan.FromSeconds(10) };
    }

    // JSON строкой: так отправляется Content-Length, без него runserver не видит тело запроса
    static StringContent Json(object data) =>
        new(JsonSerializer.Serialize(data), System.Text.Encoding.UTF8, "application/json");

    // false, если пользователь не администратор
    public async Task<bool> LoginAsync(string username, string password)
    {
        http.DefaultRequestHeaders.Authorization = null;
        var response = await http.PostAsync("token/", Json(new { username, password }));
        if (response.StatusCode == System.Net.HttpStatusCode.BadRequest)
            throw new InvalidOperationException("Неверный логин или пароль");
        response.EnsureSuccessStatusCode();
        var reply = await response.Content.ReadFromJsonAsync<TokenReply>();
        http.DefaultRequestHeaders.Authorization = new AuthenticationHeaderValue("Token", reply.Token);
        return (await http.GetFromJsonAsync<Me>("me/")).IsStaff;
    }

    // API отдаёт списки страницами, поэтому читаем все по очереди
    public async Task<List<T>> GetAllAsync<T>(string url)
    {
        var all = new List<T>();
        while (url != null)
        {
            var page = await http.GetFromJsonAsync<Page<T>>(url);
            all.AddRange(page.Results);
            url = page.Next;
        }
        return all;
    }

    public async Task PatchAsync(string url, object data)
    {
        var response = await http.PatchAsync(url, Json(data));
        response.EnsureSuccessStatusCode();
    }

    public static async Task RunSafe(Func<Task> action)
    {
        try { await action(); }
        catch (InvalidOperationException e) { MessageBox.Show(e.Message); }
        catch (Exception e) when (e is HttpRequestException or TaskCanceledException or JsonException)
        {
            MessageBox.Show("Сервер временно недоступен. Повторите попытку позже");
        }
        catch (IOException) { MessageBox.Show("Не удалось записать файл. Закройте его в Excel"); }
    }
}
