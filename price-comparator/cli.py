#!/usr/bin/env python3
import argparse
import sys
import json
import os
from datetime import datetime

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from scraper.jd import JDScraper
from scraper.taobao import TaobaoScraper
from scraper.pdd import PDDScraper
from processor.comparator import compare_products
from visualization.charts import generate_price_compare_chart, generate_platform_stats_chart


def collect_products(keyword, platforms=None, use_mock=True, per_platform=10):
    if platforms is None:
        platforms = ["京东", "淘宝", "拼多多"]

    scrapers = []
    if "京东" in platforms:
        scrapers.append(JDScraper(use_mock=use_mock))
    if "淘宝" in platforms:
        scrapers.append(TaobaoScraper(use_mock=use_mock))
    if "拼多多" in platforms:
        scrapers.append(PDDScraper(use_mock=use_mock))

    all_products = []
    for scraper in scrapers:
        print(f"[*] Collecting from {scraper.get_platform_name()}...")
        try:
            products = scraper.search(keyword, page_size=per_platform)
            all_products.extend(products)
            print(f"    -> Got {len(products)} products")
        except Exception as e:
            print(f"    -> Error: {e}")

    return all_products


def print_table(products, limit=20):
    if not products:
        print("No products found.")
        return

    display = products[:limit]

    print(f"\n{'Rank':<5} {'Platform':<8} {'Price':>8} {'Sales':>10} {'Rating':>7}  Name")
    print("-" * 100)

    for i, p in enumerate(display, 1):
        name = p.name[:40] + "..." if len(p.name) > 40 else p.name
        sales_str = f"{p.sales/10000:.1f}w" if p.sales >= 10000 else str(p.sales)
        print(f"{i:<5} {p.platform:<8} ¥{p.price:>7.2f} {sales_str:>10} {p.shop_rating:>6.1f}  {name}")


def print_platform_stats(platform_stats):
    print("\n" + "=" * 60)
    print("Platform Statistics")
    print("=" * 60)
    print(f"{'Platform':<10} {'Count':>6} {'Avg Price':>10} {'Min Price':>10} {'Max Price':>10} {'Avg Rating':>10}")
    print("-" * 60)

    for platform, stats in platform_stats.items():
        print(
            f"{platform:<10} {stats['count']:>6} "
            f"¥{stats['price_avg']:>9.2f} "
            f"¥{stats['price_min']:>9.2f} "
            f"¥{stats['price_max']:>9.2f} "
            f"{stats['rating_avg']:>9.2f}"
        )


def print_recommendations(recommendations):
    print("\n" + "=" * 60)
    print("Cost-Effectiveness Recommendations")
    print("=" * 60)

    for i, p in enumerate(recommendations, 1):
        name = p.name[:50] + "..." if len(p.name) > 50 else p.name
        tag_str = " | ".join(p.tags[:3]) if p.tags else ""
        print(f"\n  [{i}] {name}")
        print(f"      Platform: {p.platform} | Price: ¥{p.price:.2f} | Sales: {p.sales} | Rating: {p.shop_rating}")
        if tag_str:
            print(f"      Tags: {tag_str}")
        print(f"      URL: {p.url}")


def main():
    parser = argparse.ArgumentParser(
        description="E-commerce Price Comparator - Compare product prices across JD, Taobao, and PDD",
        formatter_class=argparse.RawDescriptionHelpFormatter,
        epilog="""
Examples:
  python cli.py -k "iPhone 15"
  python cli.py -k "无线耳机" -p 京东 淘宝
  python cli.py -k "笔记本电脑" --output result.json
  python cli.py -k "智能手表" --chart
        """
    )

    parser.add_argument("-k", "--keyword", required=True, help="Search keyword")
    parser.add_argument(
        "-p", "--platforms",
        nargs="+",
        default=["京东", "淘宝", "拼多多"],
        help="Platforms to search (default: 京东 淘宝 拼多多)"
    )
    parser.add_argument("-n", "--num", type=int, default=10, help="Number of products per platform (default: 10)")
    parser.add_argument("--no-mock", action="store_true", help="Use real scraping (requires network, may fail)")
    parser.add_argument("--output", "-o", help="Output JSON file path")
    parser.add_argument("--chart", action="store_true", help="Generate chart images (requires matplotlib)")
    parser.add_argument("--top", type=int, default=20, help="Number of products to display (default: 20)")

    args = parser.parse_args()

    print("=" * 60)
    print("  E-commerce Price Comparator Tool")
    print("=" * 60)
    print(f"  Keyword: {args.keyword}")
    print(f"  Platforms: {', '.join(args.platforms)}")
    print(f"  Mode: {'Real' if args.no_mock else 'Mock'}")
    print("=" * 60)

    use_mock = not args.no_mock
    products = collect_products(args.keyword, args.platforms, use_mock, args.num)

    print(f"\n[*] Total collected: {len(products)} products")

    result = compare_products(args.keyword, products)

    print(f"[*] After deduplication: {result.total_count} products")
    print(f"[*] Price range: ¥{result.price_min:.2f} ~ ¥{result.price_max:.2f}")
    print(f"[*] Average price: ¥{result.price_avg:.2f}")

    print_table(result.products, limit=args.top)

    print_platform_stats(result.platform_stats)

    print_recommendations(result.recommendations)

    if args.chart:
        print("\n[*] Generating charts...")
        price_chart = generate_price_compare_chart(result.products)
        stats_chart = generate_platform_stats_chart(result.platform_stats)
        if price_chart:
            print("    -> Price comparison chart generated")
        if stats_chart:
            print("    -> Platform statistics chart generated")

    if args.output:
        output_data = result.to_dict()
        with open(args.output, "w", encoding="utf-8") as f:
            json.dump(output_data, f, ensure_ascii=False, indent=2)
        print(f"\n[*] Results saved to: {args.output}")

    print("\n[*] Done!")


if __name__ == "__main__":
    main()
