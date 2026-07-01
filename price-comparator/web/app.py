import sys
import os

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from flask import Flask, render_template, request, jsonify

from scraper.jd import JDScraper
from scraper.taobao import TaobaoScraper
from scraper.pdd import PDDScraper
from scraper.mock_data import generate_price_history
from processor.comparator import compare_products
from visualization.charts import get_chart_data, generate_price_trend_chart

app = Flask(__name__)


def collect_and_compare(keyword, platforms=None, use_mock=True, per_platform=10):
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
        try:
            products = scraper.search(keyword, page_size=per_platform)
            all_products.extend(products)
        except Exception:
            pass

    result = compare_products(keyword, all_products)
    charts = get_chart_data(result)
    trend_data = generate_price_trend_chart(keyword)

    return {
        "result": result.to_dict(),
        "charts": charts,
        "trend": trend_data,
    }


def get_demo_data():
    keyword = "无线蓝牙耳机"
    return collect_and_compare(keyword, use_mock=True, per_platform=12)


@app.route("/")
def index():
    demo = get_demo_data()
    return render_template("index.html", demo=demo)


@app.route("/api/search", methods=["POST"])
def api_search():
    data = request.get_json()
    keyword = data.get("keyword", "").strip()

    if not keyword:
        return jsonify({"error": "Please enter a search keyword"}), 400

    platforms = data.get("platforms", ["京东", "淘宝", "拼多多"])
    use_mock = data.get("use_mock", True)
    per_platform = data.get("per_platform", 10)

    try:
        result = collect_and_compare(keyword, platforms, use_mock, per_platform)
        return jsonify(result)
    except Exception as e:
        return jsonify({"error": str(e)}), 500


@app.route("/api/demo")
def api_demo():
    demo = get_demo_data()
    return jsonify(demo)


@app.route("/api/trend")
def api_trend():
    keyword = request.args.get("keyword", "手机")
    trend_data = generate_price_trend_chart(keyword)
    return jsonify(trend_data)


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000, debug=True)
