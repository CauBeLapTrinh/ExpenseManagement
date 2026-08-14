package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class Category(
    val id: String,
    val nameVi: String,
    val nameEn: String,
    val type: TransactionType,
    val iconName: String,
    val colorHex: String
) {
    val composeColor: Color
        get() = try {
            Color(android.graphics.Color.parseColor(colorHex))
        } catch (e: Exception) {
            Color(0xFF00796B)
        }

    val icon: ImageVector
        get() = getIconByName(iconName)

    companion object {
        val expenseCategories = listOf(
            Category("food", "Ăn uống", "Food & Dining", TransactionType.EXPENSE, "restaurant", "#FF7043"),
            Category("shopping", "Mua sắm", "Shopping", TransactionType.EXPENSE, "shopping_bag", "#EC407A"),
            Category("transport", "Di chuyển", "Transport", TransactionType.EXPENSE, "directions_bus", "#42A5F5"),
            Category("housing", "Nhà cửa & Tiện ích", "Housing & Bills", TransactionType.EXPENSE, "home", "#AB47BC"),
            Category("entertainment", "Giải trí", "Entertainment", TransactionType.EXPENSE, "movie", "#FFB300"),
            Category("health", "Sức khỏe & Y tế", "Health", TransactionType.EXPENSE, "local_hospital", "#26A69A"),
            Category("education", "Học tập & Sách", "Education", TransactionType.EXPENSE, "school", "#5C6BC0"),
            Category("travel", "Du lịch", "Travel", TransactionType.EXPENSE, "flight", "#26C6DA"),
            Category("other_expense", "Chi tiêu khác", "Other", TransactionType.EXPENSE, "more_horiz", "#8D6E63")
        )

        val incomeCategories = listOf(
            Category("salary", "Lương chính", "Salary", TransactionType.INCOME, "work", "#10B981"),
            Category("bonus", "Tiền thưởng", "Bonus", TransactionType.INCOME, "card_giftcard", "#06B6D4"),
            Category("investment", "Đầu tư & Cổ phiếu", "Investments", TransactionType.INCOME, "trending_up", "#8B5CF6"),
            Category("freelance", "Làm thêm / Freelance", "Freelance", TransactionType.INCOME, "attach_money", "#3B82F6"),
            Category("gift", "Quà tặng / Trợ cấp", "Gifts", TransactionType.INCOME, "card_giftcard", "#F43F5E"),
            Category("other_income", "Thu nhập khác", "Other Income", TransactionType.INCOME, "account_balance", "#00897B")
        )

        val allCategories = expenseCategories + incomeCategories

        fun findById(id: String): Category? = allCategories.find { it.id == id }

        fun getIconByName(name: String): ImageVector {
            return when (name) {
                "restaurant" -> Icons.Default.Restaurant
                "shopping_bag" -> Icons.Default.ShoppingBag
                "directions_bus" -> Icons.Default.DirectionsBus
                "home" -> Icons.Default.Home
                "movie" -> Icons.Default.Movie
                "local_hospital" -> Icons.Default.LocalHospital
                "school" -> Icons.Default.School
                "flight" -> Icons.Default.Flight
                "work" -> Icons.Default.Work
                "card_giftcard" -> Icons.Default.CardGiftcard
                "trending_up" -> Icons.Default.TrendingUp
                "attach_money" -> Icons.Default.AttachMoney
                "account_balance" -> Icons.Default.AccountBalance
                else -> Icons.Default.MoreHoriz
            }
        }
    }
}
