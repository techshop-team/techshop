from django.conf import settings
from django.core.validators import MaxValueValidator, MinValueValidator
from django.db import models
User = settings.AUTH_USER_MODEL

class Category(models.Model):
    name = models.CharField("Название", max_length=100)
    parent = models.ForeignKey("self", models.CASCADE, null=True, blank=True)
    def __str__(self): return self.name

class Product(models.Model):
    category = models.ForeignKey(Category, models.CASCADE)
    name = models.CharField("Название", max_length=200)
    description = models.TextField("Описание", blank=True)
    price = models.DecimalField("Цена", max_digits=10, decimal_places=2, validators=[MinValueValidator(0)])
    stock = models.PositiveIntegerField("Остаток", default=0)
    def __str__(self): return self.name

class PromoCode(models.Model):
    code = models.CharField(max_length=30, unique=True)
    percent = models.PositiveIntegerField(validators=[MinValueValidator(1), MaxValueValidator(90)])
    def __str__(self): return self.code

class Cart(models.Model):
    user = models.ForeignKey(User, models.CASCADE)
    product = models.ForeignKey(Product, models.CASCADE)
    quantity = models.PositiveIntegerField(default=1, validators=[MinValueValidator(1)])

class Order(models.Model):
    user = models.ForeignKey(User, models.CASCADE)
    promo = models.ForeignKey(PromoCode, models.SET_NULL, null=True, blank=True)
    address = models.CharField("Адрес", max_length=300)
    status = models.CharField("Статус", max_length=10, default="new", choices=[("new","Новый"),("paid","Оплачен"),("shipped","Отправлен"),("done","Выполнен")])
    total = models.DecimalField("Сумма", max_digits=12, decimal_places=2, default=0)
    created = models.DateTimeField(auto_now_add=True)

class OrderItem(models.Model):
    order = models.ForeignKey(Order, models.CASCADE, related_name="items")
    product = models.ForeignKey(Product, models.SET_NULL, null=True)
    price = models.DecimalField(max_digits=10, decimal_places=2)
    quantity = models.PositiveIntegerField()
