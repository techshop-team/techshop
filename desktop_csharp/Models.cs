using System.Text.Json.Serialization;
namespace TechShopAdmin;

public class Order
{
    public int Id { get; set; }
    public string Address { get; set; }
    public string Status { get; set; }
    public decimal Total { get; set; }
    public DateTime Created { get; set; }
}
public class Product
{
    public int Id { get; set; }
    public string Name { get; set; }
    public decimal Price { get; set; }
    public int Stock { get; set; }
}
public class Page<T>
{
    public string Next { get; set; }
    public List<T> Results { get; set; }
}
public class Me
{
    [JsonPropertyName("is_staff")] public bool IsStaff { get; set; }
}
public class TokenReply
{
    public string Token { get; set; }
}
