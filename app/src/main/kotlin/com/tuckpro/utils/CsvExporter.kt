package com.tuckpro.utils

import android.content.Context
import com.tuckpro.domain.usecase.reports.SalesReportData
import com.tuckpro.domain.usecase.reports.InventoryReportData
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * CSV Exporter Utility
 * Generates CSV exports for reports, fully offline capable
 */
object CsvExporter {
    
    private val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    private val dateTimeFormat = SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault())
    
    /**
     * Export Sales Report to CSV
     * Returns the file path if successful, null otherwise
     */
    fun exportSalesReportToCsv(
        context: Context,
        report: SalesReportData,
        fileName: String = "sales_report_${dateFormat.format(Date())}.csv"
    ): String? {
        return try {
            val csvFile = createCsvFile(context, fileName)
            val csvContent = generateSalesReportCsv(report)
            csvFile.writeText(csvContent)
            csvFile.absolutePath
        } catch (e: Exception) {
            android.util.Log.e("CsvExporter", "Error exporting sales report to CSV", e)
            null
        }
    }
    
    /**
     * Export Inventory Report to CSV
     * Returns the file path if successful, null otherwise
     */
    fun exportInventoryReportToCsv(
        context: Context,
        report: InventoryReportData,
        fileName: String = "inventory_report_${dateFormat.format(Date())}.csv"
    ): String? {
        return try {
            val csvFile = createCsvFile(context, fileName)
            val csvContent = generateInventoryReportCsv(report)
            csvFile.writeText(csvContent)
            csvFile.absolutePath
        } catch (e: Exception) {
            android.util.Log.e("CsvExporter", "Error exporting inventory report to CSV", e)
            null
        }
    }
    
    /**
     * Create a CSV file in the app's cache directory
     */
    private fun createCsvFile(context: Context, fileName: String): File {
        val csvDir = File(context.cacheDir, "reports/csv")
        if (!csvDir.exists()) {
            csvDir.mkdirs()
        }
        return File(csvDir, fileName)
    }
    
    /**
     * Escape CSV values to handle commas, quotes, and newlines
     */
    private fun escapeCsvValue(value: String): String {
        return if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }
    
    /**
     * Generate Sales Report CSV content
     */
    private fun generateSalesReportCsv(report: SalesReportData): String {
        val sb = StringBuilder()
        
        // Header with metadata
        sb.append("Sales Report\n")
        sb.append("Generated,${timeFormat.format(Date())}\n")
        sb.append("Period,${report.period.uppercase()}\n")
        sb.append("\n")
        
        // Summary Section
        sb.append("SUMMARY\n")
        sb.append("Metric,Value\n")
        sb.append("Total Revenue,${report.totalRevenue}\n")
        sb.append("Total Transactions,${report.totalTransactions}\n")
        sb.append("Average Transaction,${report.averageTransaction}\n")
        sb.append("\n")
        
        // Payment Methods Section
        if (report.paymentMethods.isNotEmpty()) {
            sb.append("PAYMENT METHODS\n")
            sb.append("Payment Method,Amount,Percentage\n")
            report.paymentMethods.forEach { (method, amount) ->
                val percentage = if (report.totalRevenue > 0) {
                    ((amount.toFloat() / report.totalRevenue.toFloat()) * 100).toInt()
                } else {
                    0
                }
                sb.append("${escapeCsvValue(method)},${amount},${percentage}%\n")
            }
            sb.append("\n")
        }
        
        // Daily Sales Section
        if (report.salesByDay.isNotEmpty()) {
            sb.append("DAILY SALES\n")
            sb.append("Date,Revenue,Transaction Count\n")
            report.salesByDay.forEach { daily ->
                val dayFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
                sb.append("${dayFormat.format(daily.date)},${daily.revenue},${daily.transactionCount}\n")
            }
            sb.append("\n")
        }
        
        // Top Products Section
        if (report.topProducts.isNotEmpty()) {
            sb.append("TOP PRODUCTS\n")
            sb.append("Product Name,Quantity Sold,Revenue\n")
            report.topProducts.take(20).forEach { product ->
                sb.append("${escapeCsvValue(product.productName)},${product.quantitySold},${product.revenue}\n")
            }
            sb.append("\n")
        }
        
        // Transactions Detail Section
        if (report.sales.isNotEmpty()) {
            sb.append("TRANSACTIONS\n")
            sb.append("Transaction ID,Date,Amount,Payment Method,Items Count\n")
            report.sales.take(100).forEach { sale ->
                sb.append("${sale.id},${dateTimeFormat.format(sale.createdAt)},${sale.totalAmount},${escapeCsvValue(sale.paymentMethod)},${sale.itemCount}\n")
            }
        }
        
        return sb.toString()
    }
    
    /**
     * Generate Inventory Report CSV content
     */
    private fun generateInventoryReportCsv(report: InventoryReportData): String {
        val sb = StringBuilder()
        
        // Header with metadata
        sb.append("Inventory Report\n")
        sb.append("Generated,${timeFormat.format(Date())}\n")
        sb.append("\n")
        
        // Summary Section
        sb.append("SUMMARY\n")
        sb.append("Metric,Value\n")
        sb.append("Total Products,${report.totalProducts}\n")
        sb.append("Total Inventory Value,${report.totalValue}\n")
        sb.append("In Stock,${report.inStockProducts.size}\n")
        sb.append("Low Stock,${report.lowStockProducts.size}\n")
        sb.append("Out of Stock,${report.outOfStockProducts.size}\n")
        sb.append("\n")
        
        // Out of Stock Products
        if (report.outOfStockProducts.isNotEmpty()) {
            sb.append("OUT OF STOCK PRODUCTS\n")
            sb.append("Product Name,SKU,Minimum Stock,Cost Price,Category\n")
            report.outOfStockProducts.forEach { product ->
                sb.append("${escapeCsvValue(product.name)},${escapeCsvValue(product.sku)},${product.minimumStock},${product.costPrice},${escapeCsvValue(product.category)}\n")
            }
            sb.append("\n")
        }
        
        // Low Stock Products
        if (report.lowStockProducts.isNotEmpty()) {
            sb.append("LOW STOCK PRODUCTS\n")
            sb.append("Product Name,SKU,Current Stock,Minimum Stock,Stock Value,Category\n")
            report.lowStockProducts.forEach { product ->
                val stockValue = product.currentStock.toLong() * product.costPrice
                sb.append("${escapeCsvValue(product.name)},${escapeCsvValue(product.sku)},${product.currentStock},${product.minimumStock},${stockValue},${escapeCsvValue(product.category)}\n")
            }
            sb.append("\n")
        }
        
        // In Stock Products
        if (report.inStockProducts.isNotEmpty()) {
            sb.append("IN STOCK PRODUCTS (all)\n")
            sb.append("Product Name,SKU,Current Stock,Selling Price,Cost Price,Stock Value,Category\n")
            report.inStockProducts.forEach { product ->
                val stockValue = product.currentStock.toLong() * product.costPrice
                sb.append("${escapeCsvValue(product.name)},${escapeCsvValue(product.sku)},${product.currentStock},${product.sellingPrice},${product.costPrice},${stockValue},${escapeCsvValue(product.category)}\n")
            }
            sb.append("\n")
        }
        
        // All Products Summary
        sb.append("ALL PRODUCTS SUMMARY\n")
        sb.append("Product Name,SKU,Current Stock,Minimum Stock,Status,Stock Value\n")
        report.allProducts.filter { it.isActive }.forEach { product ->
            val stockValue = product.currentStock.toLong() * product.costPrice
            val status = when {
                product.currentStock == 0 -> "Out of Stock"
                product.currentStock <= product.minimumStock -> "Low Stock"
                else -> "In Stock"
            }
            sb.append("${escapeCsvValue(product.name)},${escapeCsvValue(product.sku)},${product.currentStock},${product.minimumStock},${status},${stockValue}\n")
        }
        
        return sb.toString()
    }
}
