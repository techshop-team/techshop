from django.contrib import messages
from django.contrib.auth import login
from django.contrib.auth.decorators import login_required
from django.contrib.auth.forms import UserCreationForm
from django.core.paginator import Paginator
from django.db.models import Q
from django.shortcuts import get_object_or_404, redirect, render
from django.views.decorators.http import require_POST
from .models import Cart, Category, Order, Product
from .services import checkout

def catalog(r):
    items = Product.objects.order_by("id")
    cat, q = r.GET.get("cat",""), r.GET.get("q","")
    if cat.isdigit(): items = items.filter(Q(category_id=cat) | Q(category__parent_id=cat))
    if q: items = items.filter(name__icontains=q)
    return render(r, "catalog.html", {"page": Paginator(items, 9).get_page(r.GET.get("page")), "categories": Category.objects.all(), "cat": cat, "q": q})

@login_required
@require_POST
def add(r, pk):
    line, new = Cart.objects.get_or_create(user=r.user, product=get_object_or_404(Product, pk=pk))
    if not new:
        line.quantity += 1
        line.save()
    return redirect("cart")

@login_required
def cart(r):
    if r.method == "POST":
        if "remove" in r.POST:
            Cart.objects.filter(user=r.user, pk=r.POST["remove"]).delete()
        else:
            try:
                checkout(r.user, r.POST["address"], r.POST.get("promo",""))
                return redirect("orders")
            except ValueError as e: messages.error(r, str(e))
        return redirect("cart")
    lines = Cart.objects.filter(user=r.user)
    return render(r, "cart.html", {"lines": lines, "total": sum(l.product.price*l.quantity for l in lines)})

@login_required
def orders(r):
    return render(r, "orders.html", {"orders": Order.objects.filter(user=r.user).order_by("-id")})

def register(r):
    form = UserCreationForm(r.POST or None)
    if form.is_valid():
        login(r, form.save())
        return redirect("/")
    return render(r, "registration/register.html", {"form": form})
