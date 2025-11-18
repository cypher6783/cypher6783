const API_BASE_URL = 'http://localhost:8080/api';

const API_ENDPOINTS = {
    LOGIN: `${API_BASE_URL}/auth/login`,
    CHANGE_PASSWORD: `${API_BASE_URL}/auth/change-password`,
    
    // Admin endpoints
    ADMIN_USERS: `${API_BASE_URL}/admin/users`,
    ADMIN_STUDENTS: `${API_BASE_URL}/admin/students`,
    ADMIN_COURSES: `${API_BASE_URL}/admin/courses`,
    ADMIN_LECTURERS: `${API_BASE_URL}/admin/lecturers`,
    ADMIN_GENERATE_RESULT: `${API_BASE_URL}/admin/results/generate`,
    
    // Lecturer endpoints
    LECTURER_COURSES: `${API_BASE_URL}/lecturer/courses`,
    LECTURER_SCORES: `${API_BASE_URL}/lecturer/scores`,
    LECTURER_PUBLISH_SCORES: `${API_BASE_URL}/lecturer/scores/publish`,
    
    // Student endpoints
    STUDENT_PROFILE: `${API_BASE_URL}/student/profile`,
    STUDENT_SCORES: `${API_BASE_URL}/student/scores`,
    STUDENT_RESULTS: `${API_BASE_URL}/student/results`,
};
