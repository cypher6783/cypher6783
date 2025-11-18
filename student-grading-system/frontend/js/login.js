document.addEventListener('DOMContentLoaded', () => {
    if (AuthManager.isAuthenticated()) {
        const user = AuthManager.getUser();
        AuthManager.redirectToDashboard(user.role);
        return;
    }

    const loginForm = document.getElementById('loginForm');
    const changePasswordModal = document.getElementById('changePasswordModal');
    const changePasswordForm = document.getElementById('changePasswordForm');

    loginForm.addEventListener('submit', async (e) => {
        e.preventDefault();

        const username = document.getElementById('username').value;
        const password = document.getElementById('password').value;

        try {
            const response = await fetch(API_ENDPOINTS.LOGIN, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ username, password })
            });

            const result = await response.json();

            if (result.success) {
                const loginData = result.data;
                AuthManager.setToken(loginData.token);
                AuthManager.setUser({
                    username: loginData.username,
                    fullName: loginData.fullName,
                    role: loginData.role
                });

                if (loginData.firstLogin) {
                    changePasswordModal.classList.add('show');
                } else {
                    showToast('Login successful!', 'success');
                    setTimeout(() => {
                        AuthManager.redirectToDashboard(loginData.role);
                    }, 1000);
                }
            } else {
                showError('errorMessage', result.message || 'Login failed');
            }
        } catch (error) {
            showError('errorMessage', 'An error occurred. Please try again.');
            console.error('Login error:', error);
        }
    });

    changePasswordForm.addEventListener('submit', async (e) => {
        e.preventDefault();

        const currentPassword = document.getElementById('currentPassword').value;
        const newPassword = document.getElementById('newPassword').value;
        const confirmPassword = document.getElementById('confirmPassword').value;

        if (newPassword !== confirmPassword) {
            showError('changePasswordError', 'Passwords do not match');
            return;
        }

        if (newPassword.length < 6) {
            showError('changePasswordError', 'Password must be at least 6 characters');
            return;
        }

        try {
            const response = await fetch(API_ENDPOINTS.CHANGE_PASSWORD, {
                method: 'POST',
                headers: AuthManager.getAuthHeaders(),
                body: JSON.stringify({ currentPassword, newPassword })
            });

            const result = await response.json();

            if (result.success) {
                showToast('Password changed successfully!', 'success');
                changePasswordModal.classList.remove('show');
                const user = AuthManager.getUser();
                setTimeout(() => {
                    AuthManager.redirectToDashboard(user.role);
                }, 1000);
            } else {
                showError('changePasswordError', result.message || 'Failed to change password');
            }
        } catch (error) {
            showError('changePasswordError', 'An error occurred. Please try again.');
            console.error('Change password error:', error);
        }
    });
});
