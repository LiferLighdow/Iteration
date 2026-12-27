package com.liferlighdow.iteration.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.liferlighdow.iteration.R
import com.liferlighdow.iteration.data.AppModel
import com.liferlighdow.iteration.data.ConfigSerializer
import com.liferlighdow.iteration.data.TodoTask
import com.liferlighdow.iteration.data.WidgetDisplayMode
import com.liferlighdow.iteration.data.WidgetModel
import com.liferlighdow.iteration.data.WidgetType
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.io.File
import java.io.FileOutputStream

fun MainViewModel.loadWidgets() {
    val saved = prefs.getString("minus_one_widgets_v3", null) ?: return
    val list = mutableListOf<WidgetModel>()
    try {
        val array = JSONArray(saved)
        for (i in 0 until array.length()) {
            ConfigSerializer.deserializeWidgetModel(array.getString(i))?.let { list.add(it) }
        }
    } catch (e: Exception) { e.printStackTrace() }
    _minusOneWidgets.value = list
}

fun MainViewModel.addWidget(type: WidgetType, pageIndex: Int = -1): Int {
    val app = getApplication<Application>()
    var label = when (type) {
        is WidgetType.Battery -> app.getString(R.string.widget_type_battery)
        is WidgetType.Clock -> app.getString(R.string.widget_type_clock)
        is WidgetType.Calendar -> app.getString(R.string.widget_type_calendar)
        is WidgetType.Photo -> app.getString(R.string.widget_type_photo)
        is WidgetType.Music -> app.getString(R.string.widget_type_music)
        is WidgetType.Note -> app.getString(R.string.widget_type_note)
        is WidgetType.Weather -> app.getString(R.string.widget_type_weather)
        is WidgetType.ToDoList -> app.getString(R.string.widget_type_todo)
        is WidgetType.RSS -> app.getString(R.string.widget_type_rss)
        is WidgetType.Countdown -> app.getString(R.string.widget_type_countdown)
        is WidgetType.Stack -> if (type.isWide) app.getString(R.string.widget_type_stack_wide) else app.getString(R.string.widget_type_stack)
        is WidgetType.InfoHub -> app.getString(R.string.widget_type_infohub)
        is WidgetType.InfoHub2 -> app.getString(R.string.widget_type_infohub2)
        is WidgetType.Custom -> app.getString(R.string.widget_type_custom)
    }

    if (type is WidgetType.Custom) {
        _customWidgets.value.find { it.widgetType == type }?.let {
            label = it.label
        }
    }

    if (pageIndex == -1) {
        // 加入到負一屏
        val newList = _minusOneWidgets.value + WidgetModel(widgetType = type, label = label)
        _minusOneWidgets.value = newList
        saveWidgets(newList)
        return -1
    } else {
        // 加入到指定桌面分頁
        val widget = WidgetModel(widgetType = type, label = label)
        val appModel = AppModel(
            label = label,
            uniqueId = "widget_${widget.id}",
            widget = widget
        )
        val currentPages = _pages.value.map { it.toMutableList() }.toMutableList()
        val targetIndex = pageIndex.coerceIn(0, (currentPages.size - 1).coerceAtLeast(0))
        val itemSlots = calculateUsedSlots(listOf(appModel))
        val currentSlots = if (targetIndex < currentPages.size) calculateUsedSlots(currentPages[targetIndex]) else 0

        val finalPageIndex: Int
        val cols = _desktopColumns.value.coerceAtLeast(1)
        if (targetIndex < currentPages.size && canWidgetFitOnPage(currentPages[targetIndex], type, columns = cols, rows = (pageSize / cols).coerceAtLeast(5))) {
            // 當前分頁幾何空間足夠放得下該 Widget 形狀 (例如 2x2 或 4x2)
            currentPages[targetIndex].add(appModel)
            finalPageIndex = targetIndex
        } else {
            // 當前分頁空間或形狀不足 -> 自動在目標頁面後方新增一個分頁放置 Widget
            finalPageIndex = (targetIndex + 1).coerceAtMost(currentPages.size)
            if (finalPageIndex < currentPages.size) {
                currentPages.add(finalPageIndex, mutableListOf(appModel))
            } else {
                currentPages.add(mutableListOf(appModel))
            }
        }

        reorganizeAllPages(currentPages)
        return finalPageIndex
    }
}

fun MainViewModel.removeWidget(id: String) {
    val newList = _minusOneWidgets.value.filter { it.id != id }
    _minusOneWidgets.value = newList
    saveWidgets(newList)
}

fun MainViewModel.removeWidgetWithAnimation(id: String) {
    viewModelScope.launch {
        _removingItemIds.value += id
        delay(500)
        removeWidget(id)
        _removingItemIds.value -= id
    }
}

fun MainViewModel.updateWidgetDisplayMode(id: String, mode: WidgetDisplayMode) {
    // 1. 更新負一屏的小工具
    val newList = _minusOneWidgets.value.map {
        if (it.id == id) it.copy(displayMode = mode) else it
    }
    _minusOneWidgets.value = newList
    saveWidgets(newList)

    // 2. 更新桌面分頁上的小工具 (包含資料夾內)
    fun updateItem(item: AppModel): AppModel {
        if (item.widget?.id == id) {
            return item.copy(widget = item.widget.copy(displayMode = mode))
        }
        if (item.isFolder) {
            return item.copy(folderItems = item.folderItems.map { updateItem(it) })
        }
        return item
    }

    val currentPages = _pages.value.map { page ->
        page.map { updateItem(it) }
    }
    _pages.value = currentPages
    saveLayout()
}

fun MainViewModel.reorderMinusOneWidgets(fromIndex: Int, toIndex: Int) {
    val list = _minusOneWidgets.value.toMutableList()
    if (fromIndex in list.indices && toIndex in list.indices) {
        val item = list.removeAt(fromIndex)
        list.add(toIndex, item)
        _minusOneWidgets.value = list
        saveWidgets(list)
    }
}

fun MainViewModel.saveWidgets(list: List<WidgetModel>) {
    val array = JSONArray()
    list.forEach { widget ->
        array.put(ConfigSerializer.serializeWidgetModel(widget))
    }
    prefs.edit().putString("minus_one_widgets_v3", array.toString()).apply()
}

fun MainViewModel.updateStackChildren(stackId: String, children: List<WidgetModel>, isCyclic: Boolean = false) {
    fun updateItem(item: AppModel): AppModel {
        val w = item.widget
        if (w?.id == stackId && w.widgetType is WidgetType.Stack) {
            val isWide = w.widgetType.isWide
            return item.copy(widget = w.copy(widgetType = WidgetType.Stack(children, isWide, isCyclic)))
        }
        if (item.isFolder) {
            return item.copy(folderItems = item.folderItems.map { updateItem(it) })
        }
        return item
    }

    val currentPages = _pages.value.map { page ->
        page.map { updateItem(it) }
    }
    _pages.value = currentPages

    val newMinusOne = _minusOneWidgets.value.map { widget ->
        if (widget.id == stackId && widget.widgetType is WidgetType.Stack) {
            val isWide = widget.widgetType.isWide
            widget.copy(widgetType = WidgetType.Stack(children, isWide, isCyclic))
        } else widget
    }
    _minusOneWidgets.value = newMinusOne

    saveLayout()
    saveWidgets(newMinusOne)
}

fun MainViewModel.updateNoteText(widgetId: String, text: String) {
    fun updateItem(item: AppModel): AppModel {
        val w = item.widget
        if (w?.id == widgetId && w.widgetType is WidgetType.Note) {
            return item.copy(widget = w.copy(widgetType = w.widgetType.copy(text = text)))
        }
        if (item.isFolder) {
            return item.copy(folderItems = item.folderItems.map { updateItem(it) })
        }
        return item
    }

    val currentPages = _pages.value.map { page ->
        page.map { updateItem(it) }
    }
    _pages.value = currentPages

    val newMinusOne = _minusOneWidgets.value.map { widget ->
        if (widget.id == widgetId && widget.widgetType is WidgetType.Note) {
            widget.copy(widgetType = widget.widgetType.copy(text = text))
        } else widget
    }
    _minusOneWidgets.value = newMinusOne

    saveLayout()
    saveWidgets(newMinusOne)
}

fun MainViewModel.updateTodoTasks(widgetId: String, tasks: List<TodoTask>) {
    fun updateItem(item: AppModel): AppModel {
        val w = item.widget
        if (w?.id == widgetId && w.widgetType is WidgetType.ToDoList) {
            return item.copy(widget = w.copy(widgetType = w.widgetType.copy(tasks = tasks)))
        }
        if (item.isFolder) {
            return item.copy(folderItems = item.folderItems.map { updateItem(it) })
        }
        return item
    }

    val currentPages = _pages.value.map { page ->
        page.map { updateItem(it) }
    }
    _pages.value = currentPages

    val newMinusOne = _minusOneWidgets.value.map { widget ->
        if (widget.id == widgetId && widget.widgetType is WidgetType.ToDoList) {
            widget.copy(widgetType = widget.widgetType.copy(tasks = tasks))
        } else widget
    }
    _minusOneWidgets.value = newMinusOne

    saveLayout()
    saveWidgets(newMinusOne)
}

fun MainViewModel.updatePhotoWidgetUri(widgetId: String, uri: String) {
    fun updateItem(item: AppModel): AppModel {
        val w = item.widget
        if (w?.id == widgetId && w.widgetType is WidgetType.Photo) {
            return item.copy(widget = w.copy(widgetType = w.widgetType.copy(uri = uri)))
        }
        if (item.isFolder) {
            return item.copy(folderItems = item.folderItems.map { updateItem(it) })
        }
        return item
    }

    _pages.value = _pages.value.map { page -> page.map { updateItem(it) } }
    _minusOneWidgets.value = _minusOneWidgets.value.map { widget ->
        if (widget.id == widgetId && widget.widgetType is WidgetType.Photo) {
            widget.copy(widgetType = widget.widgetType.copy(uri = uri))
        } else widget
    }
    saveLayout()
    saveWidgets(_minusOneWidgets.value)
}

fun MainViewModel.saveWidgetPhoto(widgetId: String, bitmap: Bitmap) {
    val file = File(widgetPhotoDir, "$widgetId.png")
    FileOutputStream(file).use { out ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
    }
    _widgetUpdateSignal.value = System.currentTimeMillis()
    _minusOneWidgets.value = _minusOneWidgets.value.toList()
}

fun MainViewModel.getWidgetPhoto(widgetId: String): Bitmap? {
    val file = File(widgetPhotoDir, "$widgetId.png")
    return if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
}

fun MainViewModel.updateRssUrl(widgetId: String, url: String) {
    fun updateItem(item: AppModel): AppModel {
        val w = item.widget
        if (w?.id == widgetId && w.widgetType is WidgetType.RSS) {
            return item.copy(widget = w.copy(widgetType = w.widgetType.copy(url = url)))
        }
        if (item.isFolder) {
            return item.copy(folderItems = item.folderItems.map { updateItem(it) })
        }
        return item
    }

    val currentPages = _pages.value.map { page ->
        page.map { updateItem(it) }
    }
    _pages.value = currentPages

    val newMinusOne = _minusOneWidgets.value.map { widget ->
        if (widget.id == widgetId && widget.widgetType is WidgetType.RSS) {
            widget.copy(widgetType = widget.widgetType.copy(url = url))
        } else widget
    }
    _minusOneWidgets.value = newMinusOne

    saveLayout()
    saveWidgets(newMinusOne)
}

fun MainViewModel.updateCountdown(widgetId: String, name: String, timestamp: Long) {
    fun updateItem(item: AppModel): AppModel {
        val w = item.widget
        if (w?.id == widgetId && w.widgetType is WidgetType.Countdown) {
            return item.copy(widget = w.copy(widgetType = w.widgetType.copy(eventName = name, targetTimestamp = timestamp)))
        }
        if (item.isFolder) {
            return item.copy(folderItems = item.folderItems.map { updateItem(it) })
        }
        return item
    }

    _pages.value = _pages.value.map { page -> page.map { updateItem(it) } }
    _minusOneWidgets.value = _minusOneWidgets.value.map { widget ->
        if (widget.id == widgetId && widget.widgetType is WidgetType.Countdown) {
            widget.copy(widgetType = widget.widgetType.copy(eventName = name, targetTimestamp = timestamp))
        } else widget
    }
    saveLayout()
    saveWidgets(_minusOneWidgets.value)
}

fun MainViewModel.updateMusicWidgetTargetPackage(widgetId: String, targetPackage: String?) {
    fun updateItem(item: AppModel): AppModel {
        val w = item.widget
        if (w?.id == widgetId && w.widgetType is WidgetType.Music) {
            return item.copy(widget = w.copy(widgetType = w.widgetType.copy(targetPackage = targetPackage)))
        }
        if (item.isFolder) {
            return item.copy(folderItems = item.folderItems.map { updateItem(it) })
        }
        return item
    }

    _pages.value = _pages.value.map { page -> page.map { updateItem(it) } }
    _minusOneWidgets.value = _minusOneWidgets.value.map { widget ->
        if (widget.id == widgetId && widget.widgetType is WidgetType.Music) {
            widget.copy(widgetType = widget.widgetType.copy(targetPackage = targetPackage))
        } else widget
    }
    saveLayout()
    saveWidgets(_minusOneWidgets.value)
}
