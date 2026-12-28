namespace TechShopAdmin;

public class LoginForm : Form
{
    public LoginForm(ApiClient api)
    {
        Text = "ТехноМаркет: вход";
        AutoSize = true;
        StartPosition = FormStartPosition.CenterScreen;
        var user = new TextBox { PlaceholderText = "Логин", Width = 260 };
        var pass = new TextBox { PlaceholderText = "Пароль", Width = 260, UseSystemPasswordChar = true };
        var enter = new Button { Text = "Войти", Width = 260, Height = 35 };
        var panel = new FlowLayoutPanel { FlowDirection = FlowDirection.TopDown, AutoSize = true, Padding = new Padding(20) };
        panel.Controls.AddRange(new Control[] { user, pass, enter });
        Controls.Add(panel);
        AcceptButton = enter;

        enter.Click += async (s, e) =>
        {
            enter.Enabled = false;
            await ApiClient.RunSafe(async () =>
            {
                if (await api.LoginAsync(user.Text, pass.Text)) DialogResult = DialogResult.OK;
                else MessageBox.Show("Отказано в доступе: недостаточно прав администратора");
            });
            enter.Enabled = true;
        };
    }
}
