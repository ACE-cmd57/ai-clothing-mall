from typing import List

from .base import BaseScraper
from .models import Product
from .mock_data import MockScraper


class PDDScraper(BaseScraper):
    def __init__(self, use_mock=True):
        super().__init__(delay_range=(2, 4))
        self.use_mock = use_mock
        self._mock = MockScraper("拼多多", count=10)

    def get_platform_name(self) -> str:
        return "拼多多"

    def search(self, keyword: str, page: int = 1, page_size: int = 30) -> List[Product]:
        if self.use_mock:
            return self._mock.search(keyword, page, page_size)

        try:
            return self._real_search(keyword, page, page_size)
        except Exception:
            return self._mock.search(keyword, page, page_size)

    def _real_search(self, keyword: str, page: int = 1, page_size: int = 30) -> List[Product]:
        import requests
        import json

        url = "https://mobile.yangkeduo.com/proxy/api/search"
        params = {
            "q": keyword,
            "page": page,
            "size": page_size,
        }

        response = requests.get(url, headers=self.headers, params=params, timeout=10)
        data = json.loads(response.text)
        products = []

        items = data.get("items", [])
        for item in items[:page_size]:
            try:
                name = item.get("goods_name", "")
                price = item.get("min_on_sale_group_price", 0) / 100
                sales = item.get("sales", 0)
                shop_name = item.get("mall_name", "")
                product_id = item.get("goods_id", "")
                product_url = f"https://mobile.yangkeduo.com/goods.html?goods_id={product_id}"
                img_url = item.get("image_url", "")

                product = Product(
                    platform="拼多多",
                    name=name,
                    price=price,
                    sales=sales,
                    shop_name=shop_name,
                    url=product_url,
                    image_url=img_url,
                )
                products.append(product)
            except Exception:
                continue

        return products
