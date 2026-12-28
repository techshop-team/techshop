namespace TechShopAdmin;

static class Program
{
    [STAThread]
    static void Main()
    {
        ApplicationConfiguration.Initialize();
        var api = new ApiClient();
        using var login = new LoginForm(api);
        if (login.ShowDialog() == DialogResult.OK)
            Application.Run(new MainForm(api));
    }
}
