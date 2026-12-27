from django.contrib import admin
from .models import *
@admin.register(Product)
class ProductAdmin(admin.ModelAdmin):
    list_display, list_filter, search_fields = ("name","category","price","stock"), ("category",), ("name",)
class Items(admin.TabularInline): model, extra = OrderItem, 0
@admin.register(Order)
class OrderAdmin(admin.ModelAdmin):
    list_display, list_filter, inlines = ("id","user","status","total","created"), ("status",), [Items]
admin.site.register([Category, PromoCode])
