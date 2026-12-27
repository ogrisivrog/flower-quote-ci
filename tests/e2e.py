import json
import os
import time
import unittest
from urllib.request import urlopen, Request
from urllib.error import HTTPError, URLError

base = os.environ.get("BASE_URL", "http://127.0.0.1:8080")


def request(path, method="GET"):
    try:
        with urlopen(Request(base + path, method=method), timeout=3) as response:
            return response.status, json.load(response)
    except HTTPError as error:
        return error.code, json.load(error)


class OrderAPI(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        for attempt in range(30):
            try:
                if request("/health") == (200, {"status": "ok"}):
                    return
            except (URLError, ConnectionError):
                pass
            time.sleep(1)
        raise RuntimeError("Service is not ready")

    def test_delivery(self):
        self.assertEqual(request("/quote?count=3&price=2000"),
                         (200, {"subtotal": 6000, "delivery": 500, "total": 6500}))

    def test_free_delivery(self):
        self.assertEqual(request("/quote?price=2500&count=4"),
                         (200, {"subtotal": 10000, "delivery": 0, "total": 10000}))

    def test_invalid_order(self):
        self.assertEqual(request("/quote?count=0&price=2000")[0], 400)

    def test_wrong_method(self):
        self.assertEqual(request("/quote", "POST")[0], 405)

    def test_not_found(self):
        self.assertEqual(request("/quotes")[0], 404)


if __name__ == "__main__":
    unittest.main(verbosity=2)
