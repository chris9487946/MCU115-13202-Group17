package com.example.usedcardealersvehicledatabase.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.usedcardealersvehicledatabase.data.UsedCar
import com.example.usedcardealersvehicledatabase.repository.UsedCarRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class UsedCarViewModel(private val repository: UsedCarRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: MutableStateFlow<String> = _searchQuery

    val carList: LiveData<List<UsedCar>> = _searchQuery
        .flatMapLatest { query ->
            repository.searchCars(query)
        }
        .asLiveData()

    private val _operationStatus = MutableLiveData<OperationResult>()
    val operationStatus: LiveData<OperationResult> = _operationStatus

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun insertCar(brand: String, model: String, year: Int, price: Long) {
        viewModelScope.launch {
            if (brand.isBlank() || model.isBlank()) {
                _operationStatus.value = OperationResult.Error("廠牌與車型不可為空！")
                return@launch
            }
            if (year <= 1900 || year > 2100) {
                _operationStatus.value = OperationResult.Error("請輸入有效的年份！")
                return@launch
            }
            if (price < 0) {
                _operationStatus.value = OperationResult.Error("價格不可為負數！")
                return@launch
            }

            val car = UsedCar(
                brand = brand.trim(),
                model = model.trim(),
                year = year,
                price = price
            )

            val result = repository.insertCar(car)
            result.fold(
                onSuccess = {
                    _operationStatus.value = OperationResult.Success("成功新增車輛：${car.brand} ${car.model}")
                },
                onFailure = { throwable ->
                    _operationStatus.value = OperationResult.Error(throwable.message ?: "新增失敗")
                }
            )
        }
    }

    fun updateCar(brand: String, model: String, year: Int, price: Long) {
        viewModelScope.launch {
            if (model.isBlank()) {
                _operationStatus.value = OperationResult.Error("車型不可為空！")
                return@launch
            }
            if (year <= 1900 || year > 2100) {
                _operationStatus.value = OperationResult.Error("請輸入有效的年份！")
                return@launch
            }
            if (price < 0) {
                _operationStatus.value = OperationResult.Error("價格不可為負數！")
                return@launch
            }

            val car = UsedCar(
                brand = brand.trim(),
                model = model.trim(),
                year = year,
                price = price
            )

            val result = repository.updateCar(car)
            result.fold(
                onSuccess = {
                    _operationStatus.value = OperationResult.Success("成功修改車輛資料：${car.brand}")
                },
                onFailure = { throwable ->
                    _operationStatus.value = OperationResult.Error(throwable.message ?: "修改失敗")
                }
            )
        }
    }

    fun deleteCar(car: UsedCar) {
        viewModelScope.launch {
            val result = repository.deleteCar(car)
            result.fold(
                onSuccess = {
                    _operationStatus.value = OperationResult.Success("已刪除車輛：${car.brand} ${car.model}")
                },
                onFailure = { throwable ->
                    _operationStatus.value = OperationResult.Error(throwable.message ?: "刪除失敗")
                }
            )
        }
    }

    sealed class OperationResult {
        data class Success(val message: String) : OperationResult()
        data class Error(val message: String) : OperationResult()
    }
}

class UsedCarViewModelFactory(private val repository: UsedCarRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UsedCarViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UsedCarViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
