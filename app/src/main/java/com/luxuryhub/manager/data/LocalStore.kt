package com.luxuryhub.manager.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Article(
    val articleNumber: String,
    val articleName: String,
    val category: String = "Jewellery",
    val purityOrWeight: String = "",
    val purchasedDate: String,
    val purchasedAmount: Double,
    val purchasedFrom: String,
    val quantity: Int = 1
)

data class Sale(
    val articleNumber: String,
    val articleName: String,
    val purchaseAmount: Double,
    val sellingAmount: Double,
    val discount: Double,
    val profitOrLoss: Double,
    val paymentMode: String = "Cash",
    val customerName: String,
    val customerNumber: String,
    val customerAddress: String,
    val saleDate: String
)

data class FrequentBuyer(
    val customerName: String,
    val customerNumber: String,
    val customerAddress: String,
    val totalPurchases: Int,
    val totalSpent: Double
)

class LocalStore(context: Context) {
    private val prefs = context.getSharedPreferences("luxury_hub_store", Context.MODE_PRIVATE)

    fun getShopName(): String = prefs.getString("SHOP_NAME", "The Luxury Hub") ?: "The Luxury Hub"
    fun getShopType(): String = prefs.getString("SHOP_TYPE", "Jewellery & Cosmetics") ?: "Jewellery & Cosmetics"
    fun getShopAddress(): String = prefs.getString("SHOP_ADDRESS", "Bhopal, Madhya Pradesh") ?: ""
    fun getShopPhone(): String = prefs.getString("SHOP_PHONE", "+91 9876543210") ?: ""

    fun saveShopBranding(name: String, type: String, address: String, phone: String) {
        prefs.edit()
            .putString("SHOP_NAME", name)
            .putString("SHOP_TYPE", type)
            .putString("SHOP_ADDRESS", address)
            .putString("SHOP_PHONE", phone)
            .apply()
    }

    fun getArticles(): List<Article> {
        val raw = prefs.getString("ARTICLES", "[]") ?: "[]"
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            Article(
                articleNumber = o.optString("articleNumber"),
                articleName = o.optString("articleName"),
                category = o.optString("category", "Jewellery"),
                purityOrWeight = o.optString("purityOrWeight", ""),
                purchasedDate = o.optString("purchasedDate"),
                purchasedAmount = o.optDouble("purchasedAmount", 0.0),
                purchasedFrom = o.optString("purchasedFrom"),
                quantity = o.optInt("quantity", 1)
            )
        }
    }

    fun saveArticle(article: Article) {
        val list = getArticles().toMutableList()
        val idx = list.indexOfFirst { it.articleNumber.equals(article.articleNumber, true) }
        if (idx >= 0) list[idx] = article else list.add(article)
        persistArticles(list)
    }

    fun deleteArticle(articleNumber: String) {
        persistArticles(getArticles().filterNot { it.articleNumber.equals(articleNumber, true) })
    }

    fun deleteAllArticles() {
        persistArticles(emptyList())
    }

    private fun persistArticles(list: List<Article>) {
        val arr = JSONArray()
        list.forEach { a ->
            arr.put(JSONObject().apply {
                put("articleNumber", a.articleNumber)
                put("articleName", a.articleName)
                put("category", a.category)
                put("purityOrWeight", a.purityOrWeight)
                put("purchasedDate", a.purchasedDate)
                put("purchasedAmount", a.purchasedAmount)
                put("purchasedFrom", a.purchasedFrom)
                put("quantity", a.quantity)
            })
        }
        prefs.edit().putString("ARTICLES", arr.toString()).apply()
    }

    fun getSales(): List<Sale> {
        val raw = prefs.getString("SALES", "[]") ?: "[]"
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            Sale(
                articleNumber = o.optString("articleNumber"),
                articleName = o.optString("articleName"),
                purchaseAmount = o.optDouble("purchaseAmount", 0.0),
                sellingAmount = o.optDouble("sellingAmount", 0.0),
                discount = o.optDouble("discount", 0.0),
                profitOrLoss = o.optDouble("profitOrLoss", 0.0),
                paymentMode = o.optString("paymentMode", "Cash"),
                customerName = o.optString("customerName"),
                customerNumber = o.optString("customerNumber"),
                customerAddress = o.optString("customerAddress"),
                saleDate = o.optString("saleDate")
            )
        }
    }

    fun saveSale(sale: Sale) {
        val list = getSales().toMutableList()
        list.add(sale)
        val arr = JSONArray()
        list.forEach { s ->
            arr.put(JSONObject().apply {
                put("articleNumber", s.articleNumber)
                put("articleName", s.articleName)
                put("purchaseAmount", s.purchaseAmount)
                put("sellingAmount", s.sellingAmount)
                put("discount", s.discount)
                put("profitOrLoss", s.profitOrLoss)
                put("paymentMode", s.paymentMode)
                put("customerName", s.customerName)
                put("customerNumber", s.customerNumber)
                put("customerAddress", s.customerAddress)
                put("saleDate", s.saleDate)
            })
        }
        prefs.edit().putString("SALES", arr.toString()).apply()
    }

    fun getFrequentBuyers(): List<FrequentBuyer> {
        return getSales()
            .filter { it.customerNumber.isNotBlank() || it.customerName.isNotBlank() }
            .groupBy { it.customerNumber.ifBlank { it.customerName } }
            .map { (_, group) ->
                val latest = group.last()
                FrequentBuyer(
                    customerName = latest.customerName.ifBlank { "Customer" },
                    customerNumber = latest.customerNumber,
                    customerAddress = latest.customerAddress,
                    totalPurchases = group.size,
                    totalSpent = group.sumOf { (it.sellingAmount - it.discount).coerceAtLeast(0.0) }
                )
            }
            .sortedWith(compareByDescending<FrequentBuyer> { it.totalPurchases }.thenByDescending { it.totalSpent })
    }
}
