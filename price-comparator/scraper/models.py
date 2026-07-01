from dataclasses import dataclass, field, asdict
from typing import List, Optional
from datetime import datetime


@dataclass
class Product:
    platform: str
    name: str
    price: float
    original_price: float = 0.0
    sales: int = 0
    shop_name: str = ""
    shop_rating: float = 0.0
    url: str = ""
    image_url: str = ""
    location: str = ""
    comments: int = 0
    good_rate: float = 0.0
    tags: List[str] = field(default_factory=list)
    collected_at: str = field(default_factory=lambda: datetime.now().strftime("%Y-%m-%d %H:%M:%S"))

    def to_dict(self):
        return asdict(self)


@dataclass
class PriceHistory:
    product_name: str
    platform: str
    dates: List[str] = field(default_factory=list)
    prices: List[float] = field(default_factory=list)

    def to_dict(self):
        return asdict(self)


@dataclass
class CompareResult:
    keyword: str
    total_count: int
    products: List[Product]
    price_min: float = 0.0
    price_max: float = 0.0
    price_avg: float = 0.0
    recommendations: List[Product] = field(default_factory=list)
    platform_stats: dict = field(default_factory=dict)
    collected_at: str = field(default_factory=lambda: datetime.now().strftime("%Y-%m-%d %H:%M:%S"))

    def to_dict(self):
        return {
            "keyword": self.keyword,
            "total_count": self.total_count,
            "products": [p.to_dict() for p in self.products],
            "price_min": self.price_min,
            "price_max": self.price_max,
            "price_avg": round(self.price_avg, 2),
            "recommendations": [p.to_dict() for p in self.recommendations],
            "platform_stats": self.platform_stats,
            "collected_at": self.collected_at,
        }
