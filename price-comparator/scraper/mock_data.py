import random
from typing import List
from datetime import datetime, timedelta

from .base import BaseScraper
from .models import Product


JD_SHOPS = [
    "京东自营旗舰店", "华为京东自营官方旗舰店", "小米京东自营旗舰店",
    "苹果京东自营旗舰店", "联想京东自营旗舰店", "戴尔京东自营旗舰店",
    "索尼京东自营旗舰店", "三星京东自营旗舰店", "OPPO京东自营旗舰店",
    "vivo京东自营旗舰店", "荣耀京东自营旗舰店", "一加京东自营旗舰店",
]

TAOBAO_SHOPS = [
    "天猫超市", "小米官方旗舰店", "华为官方旗舰店", "苹果官方旗舰店",
    "苏宁易购官方旗舰店", "国美官方旗舰店", "三只松鼠旗舰店",
    "良品铺子旗舰店", "百草味旗舰店", "耐克官方旗舰店",
    "阿迪达斯官方旗舰店", "优衣库官方旗舰店",
]

PDD_SHOPS = [
    "百亿补贴官方", "小米拼多多官方旗舰店", "华为拼多多旗舰店",
    "苹果数码专营店", "联想官方旗舰店", "多多买菜旗舰店",
    "品牌黑标店", "正品保障专营店", "工厂直销店", "产地直发店",
    "官方授权店", "品牌清仓店",
]

PRODUCT_TEMPLATES = {
    "手机": [
        "{brand} {model} 5G手机 {ram}+{storage} 全网通",
        "{brand} {model} Pro 旗舰手机 骁龙芯片",
        "{brand} {model} 游戏手机 电竞版",
        "{brand} {model} 折叠屏手机 5G",
    ],
    "笔记本电脑": [
        "{brand} {model} 轻薄笔记本电脑 {ram}G+{storage}G",
        "{brand} {model} 游戏笔记本电脑 RTX显卡",
        "{brand} {model} 商务办公笔记本电脑",
        "{brand} {model} 设计师笔记本电脑 2.5K屏",
    ],
    "耳机": [
        "{brand} {model} 真无线蓝牙耳机 降噪",
        "{brand} {model} 头戴式耳机 HiFi音质",
        "{brand} {model} 有线耳机 入耳式",
        "{brand} {model} 骨传导耳机 运动专用",
    ],
    "手表": [
        "{brand} {model} 智能手表 运动版",
        "{brand} {model} 机械手表 全自动",
        "{brand} {model} 电子手表 学生款",
        "{brand} {model} 手环 运动健康监测",
    ],
    "平板电脑": [
        "{brand} {model} 平板电脑 11英寸",
        "{brand} {model} Pad Pro 12.9英寸",
        "{brand} {model} 学习平板 学生专用",
        "{brand} {model} 游戏平板 高刷屏幕",
    ],
}

BRANDS = {
    "手机": ["华为", "小米", "苹果", "OPPO", "vivo", "荣耀", "三星", "一加", "真我", "魅族"],
    "笔记本电脑": ["联想", "戴尔", "惠普", "华为", "小米", "苹果", "华硕", "宏碁", "机械革命", "拯救者"],
    "耳机": ["苹果", "索尼", "小米", "华为", "漫步者", "JBL", " Bose", "森海塞尔", "OPPO", "万魔"],
    "手表": ["苹果", "华为", "小米", "三星", "卡西欧", "天梭", "浪琴", "欧米茄", "荣耀", "OPPO"],
    "平板电脑": ["苹果", "华为", "小米", "三星", "联想", "荣耀", "OPPO", "vivo", "微软", "谷歌"],
}


def _get_category(keyword: str) -> str:
    categories = list(PRODUCT_TEMPLATES.keys())
    for cat in categories:
        if cat in keyword:
            return cat
    return random.choice(categories)


def _generate_price(base_price: float, platform: str) -> tuple:
    jd_premium = 1.05
    taobao_premium = 1.0
    pdd_premium = 0.9

    if platform == "京东":
        price = base_price * jd_premium * random.uniform(0.95, 1.08)
    elif platform == "淘宝":
        price = base_price * taobao_premium * random.uniform(0.9, 1.1)
    else:
        price = base_price * pdd_premium * random.uniform(0.85, 1.0)

    original_price = price * random.uniform(1.1, 1.4)
    return round(price, 2), round(original_price, 2)


class MockScraper(BaseScraper):
    def __init__(self, platform: str, count: int = 10):
        super().__init__(delay_range=(0.01, 0.05))
        self.platform = platform
        self.count = count

    def get_platform_name(self) -> str:
        return self.platform

    def search(self, keyword: str, page: int = 1, page_size: int = 30) -> List[Product]:
        self._random_delay()
        category = _get_category(keyword)
        templates = PRODUCT_TEMPLATES[category]
        brands = BRANDS[category]

        if self.platform == "京东":
            shops = JD_SHOPS
            base_prices = {
                "手机": 3999, "笔记本电脑": 5999, "耳机": 599,
                "手表": 1299, "平板电脑": 2999,
            }
        elif self.platform == "淘宝":
            shops = TAOBAO_SHOPS
            base_prices = {
                "手机": 3799, "笔记本电脑": 5499, "耳机": 549,
                "手表": 1199, "平板电脑": 2799,
            }
        else:
            shops = PDD_SHOPS
            base_prices = {
                "手机": 3499, "笔记本电脑": 4999, "耳机": 499,
                "手表": 999, "平板电脑": 2499,
            }

        base_price = base_prices.get(category, 1000)
        products = []
        count = min(self.count, page_size)

        for i in range(count):
            brand = random.choice(brands)
            model = f"{random.choice(['X', 'Pro', 'Max', 'Ultra', 'Lite', 'Plus', 'SE'])}{random.randint(10, 30)}"
            template = random.choice(templates)
            ram = random.choice([8, 12, 16, 24])
            storage = random.choice([128, 256, 512, 1024])

            name = template.format(brand=brand, model=model, ram=ram, storage=storage)
            price, original_price = _generate_price(base_price, self.platform)
            sales = random.randint(100, 500000)
            shop_name = random.choice(shops)
            shop_rating = round(random.uniform(4.5, 5.0), 1)

            product_id = f"{self.platform}_{random.randint(1000000, 9999999)}"
            if self.platform == "京东":
                url = f"https://item.jd.com/{product_id.split('_')[1]}.html"
            elif self.platform == "淘宝":
                url = f"https://item.taobao.com/item.htm?id={product_id.split('_')[1]}"
            else:
                url = f"https://mobile.yangkeduo.com/goods.html?goods_id={product_id.split('_')[1]}"

            image_url = f"https://img.example.com/{product_id}.jpg"

            comments = int(sales * random.uniform(0.05, 0.3))
            good_rate = round(random.uniform(90, 99), 1)

            tags = []
            if price < base_price * 0.9:
                tags.append("超值优惠")
            if sales > 100000:
                tags.append("爆款热销")
            if shop_rating >= 4.9:
                tags.append("品质店铺")
            if self.platform == "京东" and "自营" in shop_name:
                tags.append("京东自营")
            if self.platform == "拼多多":
                tags.append("百亿补贴")

            product = Product(
                platform=self.platform,
                name=name,
                price=price,
                original_price=original_price,
                sales=sales,
                shop_name=shop_name,
                shop_rating=shop_rating,
                url=url,
                image_url=image_url,
                location="",
                comments=comments,
                good_rate=good_rate,
                tags=tags,
            )
            products.append(product)

        return products


def generate_price_history(keyword: str, platform: str, days: int = 30) -> dict:
    category = _get_category(keyword)
    base_prices = {
        "手机": 3999, "笔记本电脑": 5999, "耳机": 599,
        "手表": 1299, "平板电脑": 2999,
    }
    base_price = base_prices.get(category, 1000)

    if platform == "京东":
        price_factor = 1.05
    elif platform == "淘宝":
        price_factor = 1.0
    else:
        price_factor = 0.9

    dates = []
    prices = []
    current_price = base_price * price_factor

    today = datetime.now()
    for i in range(days, -1, -1):
        date = (today - timedelta(days=i)).strftime("%Y-%m-%d")
        change = random.uniform(-0.02, 0.01)
        current_price = current_price * (1 + change)
        current_price = max(base_price * price_factor * 0.8, min(base_price * price_factor * 1.2, current_price))
        dates.append(date)
        prices.append(round(current_price, 2))

    return {
        "product_name": keyword,
        "platform": platform,
        "dates": dates,
        "prices": prices,
    }
