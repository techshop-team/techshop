from rest_framework import generics, permissions, serializers, viewsets
from rest_framework.decorators import api_view
from rest_framework.response import Response
from .models import *
from django.contrib.auth.models import User
from .services import checkout

def auto(m, f="__all__"):
    meta = type("Meta", (), {"model": m, "fields": f})
    return type(m.__name__ + "S", (serializers.ModelSerializer,), {"Meta": meta})

class OrderS(serializers.ModelSerializer):
    items = auto(OrderItem, ["product","price","quantity"])(many=True, read_only=True)
    promo_code = serializers.CharField(write_only=True, required=False, allow_blank=True)
    class Meta:
        model = Order
        fields = ["id","user","address","status","total","created","items","promo_code"]
        read_only_fields = ["user","total"]
    def create(self, d):
        try: return checkout(self.context["request"].user, d["address"], d.get("promo_code",""))
        except ValueError as e: raise serializers.ValidationError(str(e))
class RegisterS(serializers.ModelSerializer):
    password = serializers.CharField(write_only=True, min_length=8)
    class Meta: model, fields = User, ["username","password"]
    def create(self, d): return User.objects.create_user(**d)

class StaffOrRead(permissions.BasePermission):
    def has_permission(self, r, view): return r.method in permissions.SAFE_METHODS or r.user.is_staff

class Categories(viewsets.ModelViewSet):
    queryset, serializer_class, permission_classes = Category.objects.order_by("id"), auto(Category), [StaffOrRead]
class Products(viewsets.ModelViewSet):
    queryset, serializer_class, permission_classes = Product.objects.order_by("id"), auto(Product), [StaffOrRead]
class CartView(viewsets.ModelViewSet):
    serializer_class, permission_classes = auto(Cart, ["id","product","quantity"]), [permissions.IsAuthenticated]
    def get_queryset(self): return Cart.objects.filter(user=self.request.user).order_by("id")
    def perform_create(self, s): s.save(user=self.request.user)
class Orders(viewsets.ModelViewSet):
    serializer_class = OrderS
    def get_permissions(self):
        staff = self.action in ("update","partial_update","destroy")
        return [permissions.IsAdminUser() if staff else permissions.IsAuthenticated()]
    def get_queryset(self):
        q = Order.objects.order_by("-id")
        return q if self.request.user.is_staff else q.filter(user=self.request.user)
class Register(generics.CreateAPIView):
    serializer_class, permission_classes = RegisterS, [permissions.AllowAny]

@api_view(["GET"])
def me(r): return Response({"username": r.user.username, "is_staff": r.user.is_staff})
