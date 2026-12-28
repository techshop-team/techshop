using System.ComponentModel;
using ClosedXML.Excel;
namespace TechShopAdmin;

public class MainForm : Form
{
    static readonly Dictionary<string, string> Statuses = new()
    {
        ["new"] = "Новый", ["paid"] = "Оплачен", ["shipped"] = "Отправлен", ["done"] = "Выполнен"
    };
    readonly ApiClient api;
    readonly DataGridView ordersGrid = Grid(), productsGrid = Grid();
    readonly ComboBox status = new() { DropDownStyle = ComboBoxStyle.DropDownList };
    readonly DateTimePicker from = Picker(), to = Picker();
    readonly TextBox search = new() { PlaceholderText = "Номер или адрес", Width = 200 };
    List<Order> orders = new();
    List<Product> products = new();
    // исходные значения, чтобы отправлять только изменённые строки
    Dictionary<int, string> oldStatus = new();
    Dictionary<int, (decimal, int)> oldProduct = new();

    public MainForm(ApiClient api)
    {
        this.api = api;
        Text = "ТехноМаркет: панель менеджера";
        Size = new Size(1000, 600);
        StartPosition = FormStartPosition.CenterScreen;

        status.Items.Add("Все статусы");
        status.Items.AddRange(Statuses.Values.ToArray());
        status.SelectedIndex = 0;
        status.SelectedIndexChanged += (s, e) => Filter();
        from.ValueChanged += (s, e) => Filter();
        to.ValueChanged += (s, e) => Filter();
        search.TextChanged += (s, e) => Filter();

        Column(ordersGrid, "Id", "№", true);
        Column(ordersGrid, "Created", "Дата", true);
        Column(ordersGrid, "Address", "Адрес", true);
        Column(ordersGrid, "Total", "Сумма, ₽", true);
        ordersGrid.Columns.Add(new DataGridViewComboBoxColumn
        {
            DataPropertyName = "Status", HeaderText = "Статус",
            DataSource = Statuses.ToList(), ValueMember = "Key", DisplayMember = "Value"
        });
        Column(productsGrid, "Id", "№", true);
        Column(productsGrid, "Name", "Товар", true);
        Column(productsGrid, "Price", "Цена, ₽", false);
        Column(productsGrid, "Stock", "Остаток", false);
        productsGrid.DataError += (s, e) => MessageBox.Show("Введите число");

        var tabs = new TabControl { Dock = DockStyle.Fill };
        tabs.TabPages.Add(Tab("Заказы", ordersGrid, status, from, to, search,
            MakeButton("Обновить", LoadAsync), MakeButton("Сохранить", SaveOrdersAsync), MakeButton("Excel", ExportAsync)));
        tabs.TabPages.Add(Tab("Склад", productsGrid,
            MakeButton("Обновить", LoadAsync), MakeButton("Сохранить", SaveProductsAsync)));
        Controls.Add(tabs);
        Load += async (s, e) => await ApiClient.RunSafe(LoadAsync);
    }

    async Task LoadAsync()
    {
        orders = await api.GetAllAsync<Order>("orders/");
        products = await api.GetAllAsync<Product>("products/");
        oldStatus = orders.ToDictionary(o => o.Id, o => o.Status);
        oldProduct = products.ToDictionary(p => p.Id, p => (p.Price, p.Stock));
        productsGrid.DataSource = new BindingList<Product>(products);
        Filter();
    }

    void Filter()
    {
        var rows = orders.Where(o =>
            (status.SelectedIndex == 0 || Statuses[o.Status] == status.Text) &&
            (!from.Checked || o.Created.Date >= from.Value.Date) &&
            (!to.Checked || o.Created.Date <= to.Value.Date) &&
            (o.Id.ToString() == search.Text || o.Address.Contains(search.Text, StringComparison.OrdinalIgnoreCase)));
        ordersGrid.DataSource = new BindingList<Order>(rows.ToList());
    }

    async Task SaveOrdersAsync()
    {
        ordersGrid.EndEdit();
        foreach (var o in orders.Where(o => o.Status != oldStatus[o.Id]).ToList())
            await api.PatchAsync($"orders/{o.Id}/", new { status = o.Status });
        await LoadAsync();
        MessageBox.Show("Сохранено");
    }

    async Task SaveProductsAsync()
    {
        productsGrid.EndEdit();
        foreach (var p in products.Where(p => (p.Price, p.Stock) != oldProduct[p.Id]).ToList())
            await api.PatchAsync($"products/{p.Id}/", new { price = p.Price, stock = p.Stock });
        await LoadAsync();
        MessageBox.Show("Сохранено");
    }

    async Task ExportAsync()
    {
        using var dialog = new SaveFileDialog { Filter = "Excel|*.xlsx", FileName = "sales.xlsx" };
        if (dialog.ShowDialog() != DialogResult.OK) return;
        var rows = ((BindingList<Order>)ordersGrid.DataSource).ToList();
        await Task.Run(() =>
        {
            using var book = new XLWorkbook();
            var sheet = book.AddWorksheet("Продажи");
            sheet.Cell(1, 1).InsertTable(rows.Select(o => new
            {
                Номер = o.Id, Дата = o.Created, Адрес = o.Address, Статус = Statuses[o.Status], Сумма = o.Total
            }));
            sheet.Cell(rows.Count + 3, 4).Value = "Итого";
            sheet.Cell(rows.Count + 3, 5).Value = rows.Sum(o => o.Total);
            sheet.Columns().AdjustToContents();
            book.SaveAs(dialog.FileName);
        });
        MessageBox.Show("Отчёт сохранён");
    }

    static DataGridView Grid() => new()
    {
        Dock = DockStyle.Fill, AutoGenerateColumns = false, AllowUserToAddRows = false,
        AllowUserToDeleteRows = false, AutoSizeColumnsMode = DataGridViewAutoSizeColumnsMode.Fill
    };
    static DateTimePicker Picker() => new() { ShowCheckBox = true, Checked = false, Format = DateTimePickerFormat.Short, Width = 120 };
    static void Column(DataGridView grid, string property, string title, bool readOnly) =>
        grid.Columns.Add(new DataGridViewTextBoxColumn { DataPropertyName = property, HeaderText = title, ReadOnly = readOnly });
    static Button MakeButton(string text, Func<Task> action)
    {
        var b = new Button { Text = text, AutoSize = true };
        b.Click += async (s, e) =>
        {
            b.Enabled = false;
            await ApiClient.RunSafe(action);
            b.Enabled = true;
        };
        return b;
    }
    static TabPage Tab(string title, DataGridView grid, params Control[] tools)
    {
        var bar = new FlowLayoutPanel { Dock = DockStyle.Top, AutoSize = true };
        bar.Controls.AddRange(tools);
        var page = new TabPage(title);
        page.Controls.Add(grid);
        page.Controls.Add(bar);
        return page;
    }
}
