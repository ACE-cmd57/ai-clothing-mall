import re
from typing import List

from .base import BaseScraper
from .models import Product
from .mock_data import MockScraper


class JDScraper(BaseScraper):
    def __init__(self, use_mock=True):
        super().__init__(delay_range=(1, 3))
        self.use_mock = use_mock
        self._mock = MockScraper("京东", count=10)

    def get_platform_name(self) -> str:
        return "京东"

    def search(self, keyword: str, page: int = 1, page_size: int = 30) -> List[Product]:
        if self.use_mock:
            return self._mock.search(keyword, page, page_size)

        try:
            return self._real_search(keyword, page, page_size)
        except Exception:
            return self._mock.search(keyword, page, page_size)

    def _real_search(self, keyword: str, page: int = 1, page_size: int = 30) -> List[Product]:
        import requests
        from bs4 import BeautifulSoup

        url = f"https://search.jd.com/Search?keyword={keyword}&page={page}"
        response = requests.get(url, headers=self.headers, timeout=10)
        response.encoding = "utf-8"

        soup = BeautifulSoup(response.text, "lxml")
        products = []

        items = soup.select(".gl-item")
        for item in items[:page_size]:
            try:
                name = item.select_one(".p-name em").get_text(strip=True) if item.select_one(".p-name em") else ""
                price_text = item.select_one(".p-price i").get_text(strip=True) if item.select_one(".p-price i") else "0"
                price = float(price_text) if price_text else 0.0
                sales_text = item.select_one(".p-commit a").get_text(strip=True) if item.select_one(".p-commit a") else "0"
                sales = self._parse_sales(sales_text)
                shop_name = item.select_one(".p-shop a").get_text(strip=True) if item.select_one(".p-shop a") else ""
                product_url = "https:" + item.select_one(".p-img a")["href"] if item.select_one(".p-img a") else ""
                img_url = "https:" + item.select_one(".p-img img")["src"] if item.select_one(".p-img img") else ""

                product = Product(
                    platform="京东",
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

    def _parse_sales(self, text: str) -> int:
        text = text.replace("+", "").replace("人付款", "").replace("人收货", "")
        if "万" in text:
            try:
                return int(float(text.replace("万", "")) * 10000)
            except ValueError:
                return 0
        try:
            return int(text)
        except ValueError:
            return 0
