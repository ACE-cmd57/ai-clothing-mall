from typing import List

from ..scraper.models import Product


def _calc_cost_performance(product: Product, all_products: List[Product]) -> float:
    if not all_products:
        return 0.0

    prices = [p.price for p in all_products]
    sales_list = [p.sales for p in all_products]
    ratings = [p.shop_rating for p in all_products]

    min_price = min(prices)
    max_price = max(prices)
    min_sales = min(sales_list)
    max_sales = max(sales_list)
    min_rating = min(ratings)
    max_rating = max(ratings)

    def normalize(val, min_val, max_val):
        if max_val == min_val:
            return 0.5
        return (val - min_val) / (max_val - min_val)

    price_score = 1 - normalize(product.price, min_price, max_price)
    sales_score = normalize(product.sales, min_sales, max_sales)
    rating_score = normalize(product.shop_rating, min_rating, max_rating)

    score = price_score * 0.4 + sales_score * 0.3 + rating_score * 0.3
    return score


def get_recommendations(products: List[Product], top_n: int = 5) -> List[Product]:
    if not products:
        return []

    scored = []
    for p in products:
        score = _calc_cost_performance(p, products)
        scored.append((p, score))

    scored.sort(key=lambda x: x[1], reverse=True)

    recommendations = []
    for i, (product, score) in enumerate(scored[:top_n]):
        product = Product(**product.to_dict())
        reason_parts = []

        if product.price <= min(p.price for p in products) * 1.1:
            reason_parts.append("价格亲民")
        if product.sales >= max(p.sales for p in products) * 0.5:
            reason_parts.append("销量领先")
        if product.shop_rating >= 4.8:
            reason_parts.append("店铺评分高")
        if len(product.tags) > 0:
            reason_parts.extend(product.tags[:2])

        if not reason_parts:
            reason_parts.append("综合性价比高")

        product.tags = [f"推荐榜第{i+1}名"] + reason_parts[:2]
        recommendations.append(product)

    return recommendations


def get_best_price(products: List[Product]) -> Product:
    if not products:
        raise ValueError("No products available")
    return min(products, key=lambda x: x.price)


def get_most_popular(products: List[Product]) -> Product:
    if not products:
        raise ValueError("No products available")
    return max(products, key=lambda x: x.sales)
