import re
from typing import List, Set
from difflib import SequenceMatcher

from ..scraper.models import Product


def _normalize_name(name: str) -> str:
    name = re.sub(r'[^\w\s]', '', name)
    name = re.sub(r'\s+', ' ', name)
    return name.strip().lower()


def _similarity(a: str, b: str) -> float:
    return SequenceMatcher(None, a, b).ratio()


def clean_products(products: List[Product]) -> List[Product]:
    cleaned = []
    for p in products:
        if not p.name or p.price <= 0:
            continue
        p.name = p.name.strip()
        p.shop_name = p.shop_name.strip()
        if p.price < 0.01:
            continue
        cleaned.append(p)
    return cleaned


def deduplicate_products(products: List[Product], threshold: float = 0.85) -> List[Product]:
    if not products:
        return []

    products = clean_products(products)
    unique_products = []
    seen_normalized: Set[str] = set()

    sorted_products = sorted(products, key=lambda x: (-x.sales, x.price))

    for product in sorted_products:
        norm_name = _normalize_name(product.name)

        is_duplicate = False
        for seen_name in seen_normalized:
            if _similarity(norm_name, seen_name) >= threshold:
                is_duplicate = True
                break

        if not is_duplicate:
            unique_products.append(product)
            seen_normalized.add(norm_name)

    return unique_products


def sort_by_price(products: List[Product], ascending: bool = True) -> List[Product]:
    return sorted(products, key=lambda x: x.price, reverse=not ascending)


def sort_by_sales(products: List[Product], descending: bool = True) -> List[Product]:
    return sorted(products, key=lambda x: x.sales, reverse=descending)


def sort_by_rating(products: List[Product], descending: bool = True) -> List[Product]:
    return sorted(products, key=lambda x: x.shop_rating, reverse=descending)
