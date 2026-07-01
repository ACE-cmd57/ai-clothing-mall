import time
import random
from typing import List
from abc import ABC, abstractmethod

from .models import Product


class BaseScraper(ABC):
    def __init__(self, delay_range=(1, 2)):
        self.delay_range = delay_range
        self.headers = {
            "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
            "Accept-Language": "zh-CN,zh;q=0.9",
        }

    def _random_delay(self):
        delay = random.uniform(*self.delay_range)
        time.sleep(delay)

    @abstractmethod
    def search(self, keyword: str, page: int = 1, page_size: int = 30) -> List[Product]:
        pass

    @abstractmethod
    def get_platform_name(self) -> str:
        pass
