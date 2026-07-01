import base64
import io
from typing import List, Dict
from datetime import datetime, timedelta

from ..scraper.models import Product, CompareResult


def generate_price_compare_chart(products: List[Product], top_n: int = 10) -> str:
    try:
        import matplotlib
        matplotlib.use("Agg")
        import matplotlib.pyplot as plt
        from matplotlib import rcParams

        rcParams["font.sans-serif"] = ["DejaVu Sans"]
        rcParams["axes.unicode_minus"] = False

        fig, ax = plt.subplots(figsize=(12, 6))

        top_products = sorted(products, key=lambda x: x.price)[:top_n]

        colors = {"京东": "#E1251B", "淘宝": "#FF4400", "拼多多": "#E02E24"}
        bar_colors = [colors.get(p.platform, "#666666") for p in top_products]

        names = [p.name[:15] + "..." if len(p.name) > 15 else p.name for p in top_products]
        prices = [p.price for p in top_products]

        bars = ax.barh(range(len(names)), prices, color=bar_colors)

        ax.set_yticks(range(len(names)))
        ax.set_yticklabels(names, fontsize=9)
        ax.set_xlabel("Price (CNY)", fontsize=11)
        ax.set_title("Product Price Comparison", fontsize=14, fontweight="bold")
        ax.invert_yaxis()

        for i, (bar, price) in enumerate(zip(bars, prices)):
            ax.text(bar.get_width() + max(prices) * 0.01, bar.get_y() + bar.get_height() / 2,
                    f"¥{price:.0f}", va="center", fontsize=9)

        from matplotlib.patches import Patch
        legend_elements = [Patch(facecolor=color, label=platform) for platform, color in colors.items()]
        ax.legend(handles=legend_elements, loc="lower right")

        plt.tight_layout()

        buf = io.BytesIO()
        plt.savefig(buf, format="png", dpi=100, bbox_inches="tight")
        plt.close(fig)
        buf.seek(0)

        img_base64 = base64.b64encode(buf.read()).decode("utf-8")
        return f"data:image/png;base64,{img_base64}"

    except ImportError:
        return ""


def generate_platform_stats_chart(platform_stats: Dict) -> str:
    try:
        import matplotlib
        matplotlib.use("Agg")
        import matplotlib.pyplot as plt
        from matplotlib import rcParams

        rcParams["font.sans-serif"] = ["DejaVu Sans"]
        rcParams["axes.unicode_minus"] = False

        fig, axes = plt.subplots(1, 3, figsize=(15, 5))

        platforms = list(platform_stats.keys())
        colors = {"京东": "#E1251B", "淘宝": "#FF4400", "拼多多": "#E02E24"}
        bar_colors = [colors.get(p, "#666666") for p in platforms]

        avg_prices = [platform_stats[p]["price_avg"] for p in platforms]
        axes[0].bar(platforms, avg_prices, color=bar_colors)
        axes[0].set_title("Average Price by Platform")
        axes[0].set_ylabel("Price (CNY)")
        for i, v in enumerate(avg_prices):
            axes[0].text(i, v + max(avg_prices) * 0.01, f"¥{v:.0f}", ha="center", fontsize=9)

        total_sales = [platform_stats[p]["sales_total"] for p in platforms]
        axes[1].bar(platforms, total_sales, color=bar_colors)
        axes[1].set_title("Total Sales by Platform")
        axes[1].set_ylabel("Sales Count")
        for i, v in enumerate(total_sales):
            axes[1].text(i, v + max(total_sales) * 0.01, f"{v/10000:.1f}w", ha="center", fontsize=9)

        avg_ratings = [platform_stats[p]["rating_avg"] for p in platforms]
        axes[2].bar(platforms, avg_ratings, color=bar_colors)
        axes[2].set_title("Average Shop Rating")
        axes[2].set_ylabel("Rating")
        axes[2].set_ylim(4, 5.1)
        for i, v in enumerate(avg_ratings):
            axes[2].text(i, v + 0.02, f"{v:.1f}", ha="center", fontsize=9)

        plt.tight_layout()

        buf = io.BytesIO()
        plt.savefig(buf, format="png", dpi=100, bbox_inches="tight")
        plt.close(fig)
        buf.seek(0)

        img_base64 = base64.b64encode(buf.read()).decode("utf-8")
        return f"data:image/png;base64,{img_base64}"

    except ImportError:
        return ""


def generate_price_trend_chart(keyword: str) -> Dict[str, dict]:
    from ..scraper.mock_data import generate_price_history

    platforms = ["京东", "淘宝", "拼多多"]
    result = {}

    for platform in platforms:
        history = generate_price_history(keyword, platform, days=30)
        result[platform] = history

    return result


def get_chart_data(compare_result: CompareResult) -> Dict:
    platforms = list(compare_result.platform_stats.keys())
    price_data = {
        "labels": platforms,
        "datasets": [
            {
                "label": "Average Price",
                "data": [compare_result.platform_stats[p]["price_avg"] for p in platforms],
                "backgroundColor": ["rgba(225, 37, 27, 0.7)", "rgba(255, 68, 0, 0.7)", "rgba(224, 46, 36, 0.7)"],
                "borderColor": ["rgb(225, 37, 27)", "rgb(255, 68, 0)", "rgb(224, 46, 36)"],
                "borderWidth": 1,
            }
        ]
    }

    top_products = compare_result.products[:15]
    product_price_data = {
        "labels": [p.name[:20] + "..." if len(p.name) > 20 else p.name for p in top_products],
        "datasets": [
            {
                "label": "Price",
                "data": [p.price for p in top_products],
                "backgroundColor": [
                    "rgba(225, 37, 27, 0.7)" if p.platform == "京东"
                    else "rgba(255, 68, 0, 0.7)" if p.platform == "淘宝"
                    else "rgba(224, 46, 36, 0.7)"
                    for p in top_products
                ],
                "borderWidth": 1,
            }
        ]
    }

    sales_data = {
        "labels": platforms,
        "datasets": [
            {
                "label": "Total Sales",
                "data": [compare_result.platform_stats[p]["sales_total"] for p in platforms],
                "backgroundColor": ["rgba(225, 37, 27, 0.7)", "rgba(255, 68, 0, 0.7)", "rgba(224, 46, 36, 0.7)"],
                "borderWidth": 1,
            }
        ]
    }

    return {
        "platform_price": price_data,
        "product_price": product_price_data,
        "platform_sales": sales_data,
    }
