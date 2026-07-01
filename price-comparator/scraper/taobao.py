from typing import List

from .base import BaseScraper
from .models import Product
from .mock_data import MockScraper


class TaobaoScraper(BaseScraper):
    def __init__(self, use_mock=True):
        super().__init__(delay_range=(2, 4))
        self.use_mock = use_mock
        self._mock = MockScraper("淘宝", count=10)

    def get_platform_name(self) -> str:
        return "淘宝"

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

        url = f"https://s.taobao.com/search?q={keyword}&s={(page-1)*44}"
        response = requests.get(url, headers=self.headers, timeout=10)
        response.encoding = "utf-8"

        soup = BeautifulSoup(response.text, "lxml")
        products = []

        items = soup.select(".items .item")
        for item in items[:page_size]:
            try:
                name = item.select_one(".title").get_text(strip=True) if item.select_one(".title") else ""
                price_text = item.select_one(".price strong").get_text(strip=True) if item.select_one(".price strong") else "0"
                price = float(price_text) if price_text else 0.0
                sales_text = item.select_one(".deal-cnt").get_text(strip=True) if item.select_one(".deal-cnt") else "0"
                sales = self._parse_sales(sales_text)
                shop_name = item.select_one(".shop").get_text(strip=True) if item.select_one(".shop") else ""
                product_url = "https:" + item.select_one(".pic a")["href"] if item.select_one(".pic a") else ""
                img_url = item.select_one(".pic img")["src"] if item.select_one(".pic img") else ""
                if img_url and img_url.startswith("//"):
                    img_url = "https:" + img_url

                product = Product(
                    platform="淘宝",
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
        text = text.replace("+", "").replace("人付款", "").replace("人收货", "").replace("笔", "")
        if "万" in text:
            try:
                return int(float(text.replace("万", "")) * 10000)
            except ValueError:
                return 0
        try:
            return int(text)
        except ValueError:
            return 0
