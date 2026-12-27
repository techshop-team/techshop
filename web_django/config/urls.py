from django.contrib import admin
from django.urls import include, path
from rest_framework.authtoken.views import obtain_auth_token
from rest_framework.routers import DefaultRouter
from shop import api, views
r = DefaultRouter()
for n, v in [("categories",api.Categories),("products",api.Products),("cart",api.CartView),("orders",api.Orders)]:
    r.register(n, v, basename=n)
urlpatterns = [path("admin/", admin.site.urls), path("api/", include(r.urls)), path("api/register/", api.Register.as_view()),
    path("api/token/", obtain_auth_token), path("api/me/", api.me), path("", views.catalog), path("cart/", views.cart, name="cart"),
    path("cart/add/<int:pk>/", views.add, name="add"), path("orders/", views.orders, name="orders"),
    path("register/", views.register, name="register"), path("accounts/", include("django.contrib.auth.urls"))]
