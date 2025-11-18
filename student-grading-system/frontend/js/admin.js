if (!AuthManager.checkAuth()) {
    throw new Error('Not authenticated');
}

const user = AuthManager.getUser();
if (user.role !== 'ADMIN') {
    window.location.href = '/index.html';
}

document.getElementById('adminName').textContent = user.fullName;
document.getElementById('userName').textContent = user.fullName;
document.getElementById('userAvatar').textContent = user.fullName.charAt(0).toUpperCase();

let studentsData = [];
let lecturersData = [];
let coursesData = [];

// Navigation
document.querySelectorAll('.nav-link').forEach(link => {
    link.addEventListener('click', (e) => {
        if (link.getAttribute('onclick')) return;
        
        e.preventDefault();
        const section = link.dataset.section;
        
        document.querySelectorAll('.nav-link').forEach(l => l.classList.remove('active'));
        link.classList.add('active');
        
        document.querySelectorAll('.content-section').forEach(s => s.classList.add('hidden'));
        document.getElementById(`${section}-section`).classList.remove('hidden');
        
        if (section === 'students') loadStudents();
        if (section === 'lecturers') loadLecturers();
        if (section === 'courses') loadCourses();
        if (section === 'results') loadStudentsForResults();
    });
});

// Load initial data
async function loadOverview() {
    try {
        const [students, lecturers, courses] = await Promise.all([
            fetch(API_ENDPOINTS.ADMIN_STUDENTS, { headers: AuthManager.getAuthHeaders() }),
            fetch(API_ENDPOINTS.ADMIN_LECTURERS, { headers: AuthManager.getAuthHeaders() }),
            fetch(API_ENDPOINTS.ADMIN_COURSES, { headers: AuthManager.getAuthHeaders() })
        ]);

        const studentsData = await students.json();
        const lecturersData = await lecturers.json();
        const coursesData = await courses.json();

        document.getElementById('totalStudents').textContent = studentsData.data?.length || 0;
        document.getElementById('totalLecturers').textContent = lecturersData.data?.length || 0;
        document.getElementById('totalCourses').textContent = coursesData.data?.length || 0;
        document.getElementById('activeUsers').textContent = 
            (studentsData.data?.length || 0) + (lecturersData.data?.length || 0) + 1;
    } catch (error) {
        console.error('Error loading overview:', error);
        showToast('Failed to load overview data', 'error');
    }
}

// Students Management
async function loadStudents() {
    try {
        const response = await fetch(API_ENDPOINTS.ADMIN_STUDENTS, {
            headers: AuthManager.getAuthHeaders()
        });
        const result = await response.json();
        
        if (result.success) {
            studentsData = result.data;
            displayStudents(studentsData);
        }
    } catch (error) {
        console.error('Error loading students:', error);
        showToast('Failed to load students', 'error');
    }
}

function displayStudents(students) {
    const tbody = document.getElementById('studentsTableBody');
    if (!students || students.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="text-center">No students found</td></tr>';
        return;
    }

    tbody.innerHTML = students.map(student => `
        <tr>
            <td>${student.matricNumber}</td>
            <td>${student.fullName}</td>
            <td>${student.department}</td>
            <td>${student.level}</td>
            <td>${student.email}</td>
            <td><span class="badge badge-success">Active</span></td>
        </tr>
    `).join('');
}

function showAddStudentModal() {
    document.getElementById('addStudentModal').classList.add('show');
}

document.getElementById('addStudentForm').addEventListener('submit', async (e) => {
    e.preventDefault();

    const studentData = {
        matricNumber: document.getElementById('matricNumber').value,
        fullName: document.getElementById('studentFullName').value,
        email: document.getElementById('studentEmail').value,
        department: document.getElementById('studentDepartment').value,
        level: parseInt(document.getElementById('studentLevel').value),
        password: document.getElementById('studentPassword').value
    };

    try {
        const response = await fetch(API_ENDPOINTS.ADMIN_STUDENTS, {
            method: 'POST',
            headers: AuthManager.getAuthHeaders(),
            body: JSON.stringify(studentData)
        });

        const result = await response.json();

        if (result.success) {
            showToast('Student added successfully', 'success');
            closeModal('addStudentModal');
            document.getElementById('addStudentForm').reset();
            loadStudents();
            loadOverview();
        } else {
            showToast(result.message || 'Failed to add student', 'error');
        }
    } catch (error) {
        console.error('Error adding student:', error);
        showToast('An error occurred', 'error');
    }
});

// Lecturers Management
async function loadLecturers() {
    try {
        const response = await fetch(API_ENDPOINTS.ADMIN_LECTURERS, {
            headers: AuthManager.getAuthHeaders()
        });
        const result = await response.json();
        
        if (result.success) {
            lecturersData = result.data;
            displayLecturers(lecturersData);
        }
    } catch (error) {
        console.error('Error loading lecturers:', error);
        showToast('Failed to load lecturers', 'error');
    }
}

function displayLecturers(lecturers) {
    const tbody = document.getElementById('lecturersTableBody');
    if (!lecturers || lecturers.length === 0) {
        tbody.innerHTML = '<tr><td colspan="4" class="text-center">No lecturers found</td></tr>';
        return;
    }

    tbody.innerHTML = lecturers.map(lecturer => `
        <tr>
            <td>${lecturer.username}</td>
            <td>${lecturer.fullName}</td>
            <td>${lecturer.email}</td>
            <td><span class="badge badge-success">Active</span></td>
        </tr>
    `).join('');
}

function showAddLecturerModal() {
    document.getElementById('addLecturerModal').classList.add('show');
}

document.getElementById('addLecturerForm').addEventListener('submit', async (e) => {
    e.preventDefault();

    const lecturerData = {
        username: document.getElementById('lecturerUsername').value,
        fullName: document.getElementById('lecturerFullName').value,
        email: document.getElementById('lecturerEmail').value,
        password: document.getElementById('lecturerPassword').value,
        role: 'LECTURER'
    };

    try {
        const response = await fetch(API_ENDPOINTS.ADMIN_USERS, {
            method: 'POST',
            headers: AuthManager.getAuthHeaders(),
            body: JSON.stringify(lecturerData)
        });

        const result = await response.json();

        if (result.success) {
            showToast('Lecturer added successfully', 'success');
            closeModal('addLecturerModal');
            document.getElementById('addLecturerForm').reset();
            loadLecturers();
            loadOverview();
        } else {
            showToast(result.message || 'Failed to add lecturer', 'error');
        }
    } catch (error) {
        console.error('Error adding lecturer:', error);
        showToast('An error occurred', 'error');
    }
});

// Courses Management
async function loadCourses() {
    try {
        const response = await fetch(API_ENDPOINTS.ADMIN_COURSES, {
            headers: AuthManager.getAuthHeaders()
        });
        const result = await response.json();
        
        if (result.success) {
            coursesData = result.data;
            displayCourses(coursesData);
        }
    } catch (error) {
        console.error('Error loading courses:', error);
        showToast('Failed to load courses', 'error');
    }
}

function displayCourses(courses) {
    const tbody = document.getElementById('coursesTableBody');
    if (!courses || courses.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" class="text-center">No courses found</td></tr>';
        return;
    }

    tbody.innerHTML = courses.map(course => `
        <tr>
            <td>${course.courseCode}</td>
            <td>${course.title}</td>
            <td>${course.creditUnit}</td>
            <td>${course.semester}</td>
            <td>${course.level}</td>
            <td>${course.lecturer ? course.lecturer.fullName : 'Not Assigned'}</td>
            <td>
                ${!course.lecturer ? `<button class="btn btn-sm btn-primary" onclick="assignLecturer(${course.id})">Assign</button>` : ''}
            </td>
        </tr>
    `).join('');
}

function showAddCourseModal() {
    document.getElementById('addCourseModal').classList.add('show');
}

document.getElementById('addCourseForm').addEventListener('submit', async (e) => {
    e.preventDefault();

    const courseData = {
        courseCode: document.getElementById('courseCode').value,
        title: document.getElementById('courseTitle').value,
        creditUnit: parseInt(document.getElementById('creditUnit').value),
        semester: document.getElementById('courseSemester').value,
        level: parseInt(document.getElementById('courseLevel').value),
        department: document.getElementById('courseDepartment').value
    };

    try {
        const response = await fetch(API_ENDPOINTS.ADMIN_COURSES, {
            method: 'POST',
            headers: AuthManager.getAuthHeaders(),
            body: JSON.stringify(courseData)
        });

        const result = await response.json();

        if (result.success) {
            showToast('Course added successfully', 'success');
            closeModal('addCourseModal');
            document.getElementById('addCourseForm').reset();
            loadCourses();
            loadOverview();
        } else {
            showToast(result.message || 'Failed to add course', 'error');
        }
    } catch (error) {
        console.error('Error adding course:', error);
        showToast('An error occurred', 'error');
    }
});

async function assignLecturer(courseId) {
    if (lecturersData.length === 0) {
        await loadLecturers();
    }

    const lecturerId = prompt('Enter Lecturer ID (check lecturers list):');
    if (!lecturerId) return;

    try {
        const response = await fetch(`${API_ENDPOINTS.ADMIN_COURSES}/${courseId}/assign-lecturer/${lecturerId}`, {
            method: 'PUT',
            headers: AuthManager.getAuthHeaders()
        });

        const result = await response.json();

        if (result.success) {
            showToast('Lecturer assigned successfully', 'success');
            loadCourses();
        } else {
            showToast(result.message || 'Failed to assign lecturer', 'error');
        }
    } catch (error) {
        console.error('Error assigning lecturer:', error);
        showToast('An error occurred', 'error');
    }
}

// Results Generation
async function loadStudentsForResults() {
    if (studentsData.length === 0) {
        await loadStudents();
    }

    const select = document.getElementById('studentSelect');
    select.innerHTML = '<option value="">-- Select Student --</option>' +
        studentsData.map(s => `<option value="${s.id}">${s.matricNumber} - ${s.fullName}</option>`).join('');
}

document.getElementById('generateResultForm').addEventListener('submit', async (e) => {
    e.preventDefault();

    const resultData = {
        studentId: document.getElementById('studentSelect').value,
        session: document.getElementById('sessionInput').value,
        semester: document.getElementById('semesterSelect').value
    };

    try {
        const response = await fetch(API_ENDPOINTS.ADMIN_GENERATE_RESULT, {
            method: 'POST',
            headers: AuthManager.getAuthHeaders(),
            body: JSON.stringify(resultData)
        });

        const result = await response.json();

        if (result.success) {
            showToast('Result generated successfully', 'success');
            displayGeneratedResult(result.data);
        } else {
            showToast(result.message || 'Failed to generate result', 'error');
        }
    } catch (error) {
        console.error('Error generating result:', error);
        showToast('An error occurred', 'error');
    }
});

function displayGeneratedResult(result) {
    const output = document.getElementById('resultOutput');
    output.innerHTML = `
        <div class="content-section">
            <h3>Result Generated Successfully</h3>
            <div class="card-grid">
                <div class="stat-card">
                    <h3>Session</h3>
                    <div class="stat-value" style="font-size: 20px;">${result.session}</div>
                </div>
                <div class="stat-card">
                    <h3>Semester</h3>
                    <div class="stat-value" style="font-size: 20px;">${result.semester}</div>
                </div>
                <div class="stat-card">
                    <h3>GPA</h3>
                    <div class="stat-value">${result.gpa.toFixed(2)}</div>
                </div>
                <div class="stat-card">
                    <h3>CGPA</h3>
                    <div class="stat-value">${result.cgpa.toFixed(2)}</div>
                </div>
            </div>
        </div>
    `;
}

function closeModal(modalId) {
    document.getElementById(modalId).classList.remove('show');
}

// Initialize
loadOverview();
