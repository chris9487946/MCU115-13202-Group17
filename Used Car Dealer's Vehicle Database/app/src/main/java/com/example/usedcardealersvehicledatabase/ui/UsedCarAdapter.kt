package com.example.usedcardealersvehicledatabase.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.usedcardealersvehicledatabase.data.UsedCar
import com.example.usedcardealersvehicledatabase.databinding.ItemUsedCarBinding
import java.text.NumberFormat
import java.util.Locale

class UsedCarAdapter(
    private val onEditClick: (UsedCar) -> Unit,
    private val onDeleteClick: (UsedCar) -> Unit
) : ListAdapter<UsedCar, UsedCarAdapter.UsedCarViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UsedCarViewHolder {
        val binding = ItemUsedCarBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return UsedCarViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UsedCarViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class UsedCarViewHolder(private val binding: ItemUsedCarBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(car: UsedCar) {
            // 廠牌首字轉大寫作為 Badge 圖示
            binding.tvBrandBadge.text = car.brand.take(1).uppercase(Locale.getDefault())

            binding.tvBrand.text = car.brand
            binding.tvModel.text = car.model
            binding.tvYear.text = "${car.year} 年產"

            // 格式化新台幣價格 (例如: NT$ 650,000)
            val formatter = NumberFormat.getCurrencyInstance(Locale.TAIWAN)
            formatter.maximumFractionDigits = 0
            binding.tvPrice.text = formatter.format(car.price)

            binding.btnEdit.setOnClickListener {
                onEditClick(car)
            }

            binding.btnDelete.setOnClickListener {
                onDeleteClick(car)
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<UsedCar>() {
            override fun areItemsTheSame(oldItem: UsedCar, newItem: UsedCar): Boolean {
                return oldItem.brand == newItem.brand
            }

            override fun areContentsTheSame(oldItem: UsedCar, newItem: UsedCar): Boolean {
                return oldItem == newItem
            }
        }
    }
}
