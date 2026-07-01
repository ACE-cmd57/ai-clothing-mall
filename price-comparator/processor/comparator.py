from typing import List, Dict
from collections import defaultdict

from ..scraper.models import Product, CompareResult


def calc_platform_stats(products: List[Product]) -> Dict[str, Dict]:
    stats = defaultdict(lambda: {"count": 0, "prices": [], "sales": [], "ratings": []})

    for p in products:
        stats[p.platform]["count"] += 1
        stats[p.platform]["prices"].append(p.price)
        stats[p.platform]["sales"].append(p.sales)
        stats[p.platform]["ratings"].append(p.shop_rating)

    result = {}
    for platform, data in stats.items():
        prices = data["prices"]
        sales = data["sales"]
        ratings = data["ratings"]
        result[platform] = {
            "count": data["count"],
            "price_min": min(prices) if prices else 0,
            "price_max": max(prices) if prices else 0,
            "price_avg": round(sum(prices) / len(prices), 2) if prices else 0,
            "sales_total": sum(sales),
            "sales_avg": round(sum(sales) / len(sales)) if sales else 0,
            "rating_avg": round(sum(ratings) / len(ratings), 2) if ratings else 0,
        }

    return result


def calc_price_stats(products: List[Product]) -> Dict:
    if not products:
        return {"min": 0, "max": 0, "avg": 0, "median": 0}

    prices = [p.price for p in products]
    prices_sorted = sorted(prices)
    n = len(prices_sorted)
    median = prices_sorted[n // 2] if n % 2 == 1 else (prices_sorted[n // 2 - 1] + prices_sorted[n // 2]) / 2

    return {
        "min": min(prices),
        "max": max(prices),
        "avg": round(sum(prices) / len(prices), 2),
        "median": round(median, 2),
    }


def compare_products(keyword: str, products: List[Product]) -> CompareResult:
    from .cleaner import deduplicate_products, sort_by_price
    from .recommender import get_recommendations

    unique = deduplicate_products(products)
    sorted_products = sort_by_price(unique, ascending=True)

    price_stats = calc_price_stats(sorted_products)
    platform_stats = calc_platform_stats(sorted_products)
    recommendations = get_recommendations(sorted_products, top_n=5)

    return CompareResult(
        keyword=keyword,
        total_count=len(sorted_products),
        products=sorted_products,
        price_min=price_stats["min"],
        price_max=price_stats["max"],
        price_avg=price_stats["avg"],
        recommendations=recommendations,
        platform_stats=platform_stats,
    )
