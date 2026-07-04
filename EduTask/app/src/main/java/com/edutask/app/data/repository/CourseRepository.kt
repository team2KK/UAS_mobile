package com.edutask.app.data.repository

import com.edutask.app.data.database.dao.CourseDao
import com.edutask.app.data.model.Course
import com.edutask.app.util.DateUtils
import kotlinx.coroutines.flow.Flow

class CourseRepository(private val courseDao: CourseDao) {

    fun getAllCourses(): Flow<List<Course>> = courseDao.getAllCourses()

    suspend fun getCourseById(id: Long): Course? = courseDao.getCourseById(id)

    suspend fun insert(course: Course): Long {
        return courseDao.insert(course.copy(createdAt = DateUtils.nowIso()))
    }

    suspend fun update(course: Course) = courseDao.update(course)

    suspend fun delete(course: Course) = courseDao.delete(course)

    suspend fun getTaskCountForCourse(courseId: Long): Int = courseDao.getTaskCountForCourse(courseId)
}
