package com.photostudio.app

data class ReferenceShot(val id: String, val title: String, val detail: String, val required: Boolean = true)

object ReferencePlan {
    val standard = listOf(
        ReferenceShot("face_front", "Лицо анфас", "Ровный свет, нейтральное выражение"),
        ReferenceShot("face_left", "Поворот 45° влево", "Видны обе стороны лица"),
        ReferenceShot("face_right", "Поворот 45° вправо", "Без широкоугольных искажений"),
        ReferenceShot("profile_left", "Левый профиль", "Голова в естественном положении"),
        ReferenceShot("profile_right", "Правый профиль", "Голова в естественном положении"),
        ReferenceShot("torso", "Верхняя часть тела", "Портрет по пояс"),
        ReferenceShot("full_front", "Полный рост спереди", "Естественная стойка"),
        ReferenceShot("full_side", "Полный рост сбоку", "Для оценки пропорций"),
        ReferenceShot("smile", "Улыбка", "Естественная, без напряжения", false)
    )
}
