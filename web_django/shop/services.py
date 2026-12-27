from django.db import transaction
from .models import *

@transaction.atomic
def checkout(user, address, code=""):
    lines = list(Cart.objects.filter(user=user))
    promo = PromoCode.objects.filter(code=code).first()
    if not lines: raise ValueError("Корзина пуста")
    if code and not promo: raise ValueError("Промокод не найден")
    order = Order.objects.create(user=user, address=address, promo=promo)
    total = 0
    for line in lines:
        p = Product.objects.select_for_update().get(pk=line.product_id)
        if p.stock < line.quantity: raise ValueError(f"Недостаточно товара: {p.name}")
        p.stock -= line.quantity
        p.save()
        OrderItem.objects.create(order=order, product=p, price=p.price, quantity=line.quantity)
        total += p.price * line.quantity
    order.total = round(total * (100 - (promo.percent if promo else 0)) / 100, 2)
    order.save()
    Cart.objects.filter(user=user).delete()
    return order
