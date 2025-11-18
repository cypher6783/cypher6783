if (!AuthManager.checkAuth()) {
    throw new Error('Not authenticated');
}

const user = AuthManager.getUser();
if (user.role !== 'LECTURER') {
    window.location.href = '/index.html';
}

document.getElementById('lecturerName').textContent = user.fullName;
document.getElementById('userName').textContent = user.fullName;
document.getElementById('userAvatar').textContent = user.fullName.charAt(0).toUpperCase();

let coursesData = [];
let selectedScores = [];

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
        
        if (section === 'scores') loadCoursesForScoreEntry();
    });
});

// Load Courses
async function loadCourses() {
    try {
        const response = await fetch(API_ENDPOINTS.LECTURER_COURSES, {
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
    const grid = document.getElementById('coursesGrid');
    
    if (!courses || courses.length === 0) {
        grid.innerHTML = '<p class="text-center">No courses assigned yet</p>';
        return;
    }

    grid.innerHTML = courses.map(course => `
        <div class="stat-card">
            <h3>${course.courseCode}</h3>
            <p style="margin: 10px 0; color: var(--text-primary); font-weight: 600;">${course.title}</p>
            <div style="display: flex; justify-content: space-between; margin-top: 15px; font-size: 14px;">
                <span><strong>Credit:</strong> ${course.creditUnit}</span>
                <span><strong>Level:</strong> ${course.level}</span>
            </div>
            <div style="margin-top: 10px; font-size: 14px;">
                <span class="badge badge-info">${course.semester} Semester</span>
            </div>
        </div>
    `).join('');
}

// Score Entry
async function loadCoursesForScoreEntry() {
    if (coursesData.length === 0) {
        await loadCourses();
    }

    const selects = [document.getElementById('courseSelect'), document.getElementById('viewCourseSelect')];
    selects.forEach(select => {
        select.innerHTML = '<option value="">-- Select Course --</option>' +
            coursesData.map(c => `<option value="${c.id}">${c.courseCode} - ${c.title}</option>`).join('');
    });
}

document.getElementById('scoreEntryForm').addEventListener('submit', async (e) => {
    e.preventDefault();

    const scoreData = {
        courseId: parseInt(document.getElementById('courseSelect').value),
        studentId: parseInt(document.getElementById('studentIdInput').value),
        session: document.getElementById('sessionInput').value,
        continuousAssessment: parseFloat(document.getElementById('caScore').value),
        examScore: parseFloat(document.getElementById('examScore').value)
    };

    try {
        const response = await fetch(API_ENDPOINTS.LECTURER_SCORES, {
            method: 'POST',
            headers: AuthManager.getAuthHeaders(),
            body: JSON.stringify(scoreData)
        });

        const result = await response.json();

        if (result.success) {
            showToast('Score entered successfully', 'success');
            document.getElementById('scoreEntryForm').reset();
        } else {
            showToast(result.message || 'Failed to enter score', 'error');
        }
    } catch (error) {
        console.error('Error entering score:', error);
        showToast('An error occurred', 'error');
    }
});

// View Course Scores
async function loadCourseScores() {
    const courseId = document.getElementById('viewCourseSelect').value;
    const session = document.getElementById('viewSessionInput').value;

    if (!courseId || !session) {
        showToast('Please select a course and enter session', 'warning');
        return;
    }

    try {
        const response = await fetch(`${API_ENDPOINTS.LECTURER_SCORES}/course/${courseId}?session=${session}`, {
            headers: AuthManager.getAuthHeaders()
        });

        const result = await response.json();

        if (result.success) {
            displayCourseScores(result.data);
        } else {
            showToast(result.message || 'Failed to load scores', 'error');
        }
    } catch (error) {
        console.error('Error loading scores:', error);
        showToast('An error occurred', 'error');
    }
}

function displayCourseScores(scores) {
    const tbody = document.getElementById('scoresTableBody');
    selectedScores = [];

    if (!scores || scores.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" class="text-center">No scores found</td></tr>';
        document.getElementById('publishScoresBtn').classList.add('hidden');
        return;
    }

    tbody.innerHTML = scores.map(score => {
        const statusBadge = score.status === 'PUBLISHED' ? 'badge-success' : 
                           score.status === 'SUBMITTED' ? 'badge-info' : 'badge-warning';
        
        return `
            <tr>
                <td>${score.student.fullName} (${score.student.matricNumber})</td>
                <td>${score.continuousAssessment}</td>
                <td>${score.examScore}</td>
                <td>${score.totalScore}</td>
                <td><span class="badge badge-info">${score.grade}</span></td>
                <td><span class="badge ${statusBadge}">${score.status}</span></td>
                <td>
                    ${score.status !== 'PUBLISHED' ? 
                        `<input type="checkbox" onchange="toggleScoreSelection(${score.id}, this.checked)">` : 
                        'Published'}
                </td>
            </tr>
        `;
    }).join('');

    document.getElementById('publishScoresBtn').classList.remove('hidden');
}

function toggleScoreSelection(scoreId, checked) {
    if (checked) {
        selectedScores.push(scoreId);
    } else {
        selectedScores = selectedScores.filter(id => id !== scoreId);
    }
}

async function publishSelectedScores() {
    if (selectedScores.length === 0) {
        showToast('Please select scores to publish', 'warning');
        return;
    }

    try {
        const response = await fetch(API_ENDPOINTS.LECTURER_PUBLISH_SCORES, {
            method: 'POST',
            headers: AuthManager.getAuthHeaders(),
            body: JSON.stringify({ scoreIds: selectedScores })
        });

        const result = await response.json();

        if (result.success) {
            showToast('Scores published successfully', 'success');
            loadCourseScores();
        } else {
            showToast(result.message || 'Failed to publish scores', 'error');
        }
    } catch (error) {
        console.error('Error publishing scores:', error);
        showToast('An error occurred', 'error');
    }
}

// Initialize
loadCourses();
