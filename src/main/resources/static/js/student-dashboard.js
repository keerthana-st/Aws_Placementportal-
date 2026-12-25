(() => {
    const session = PP.requireAuth('ROLE_STUDENT');
    if (!session) return;

    document.getElementById('sidebar-user-name').textContent = session.name || 'Student';
    document.getElementById('sidebar-user-email').textContent = session.email || '';

    let allJobs = [];
    let allApps = [];
    let selectedJobId = null;
    let selectedFile = null;
    const applyModal = new bootstrap.Modal(document.getElementById('applyModal'));

    const sectionMeta = {
        overview: ['Overview', 'Track your placement readiness and progress'],
        jobs: ['Browse Jobs', 'Explore opportunities and check instant eligibility'],
        applications: ['My Applications', 'Monitor recruitment progress and remarks'],
        profile: ['My Profile', 'Keep personal and academic details accurate'],
        resume: ['Resume', 'Upload and manage your active placement resume'],
        notifications: ['Notifications', 'Updates on jobs, applications, and announcements']
    };

    const sidebar = document.getElementById('sidebar');
    const backdrop = document.getElementById('sidebar-backdrop');
    const closeSidebar = () => { sidebar.classList.remove('open'); backdrop.classList.remove('open'); };
    document.getElementById('open-sidebar').addEventListener('click', () => { sidebar.classList.add('open'); backdrop.classList.add('open'); });
    document.getElementById('close-sidebar').addEventListener('click', closeSidebar);
    backdrop.addEventListener('click', closeSidebar);
    document.getElementById('logout-btn').addEventListener('click', () => PP.logout());

    function showSection(name) {
        document.querySelectorAll('.pp-nav-btn').forEach(b => b.classList.toggle('active', b.dataset.section === name));
        document.querySelectorAll('.pp-section').forEach(s => s.classList.toggle('active', s.id === `section-${name}`));
        const [title, sub] = sectionMeta[name] || ['Dashboard', ''];
        document.getElementById('page-title').textContent = title;
        document.getElementById('page-subtitle').textContent = sub;
        closeSidebar();

        if (name === 'overview') loadDashboard();
        if (name === 'jobs') loadJobs();
        if (name === 'applications') loadApplications();
        if (name === 'profile') loadProfile();
        if (name === 'resume') loadResume();
        if (name === 'notifications') loadNotifications();
    }

    document.querySelectorAll('.pp-nav-btn').forEach(btn => {
        btn.addEventListener('click', () => showSection(btn.dataset.section));
    });
    document.querySelectorAll('[data-jump]').forEach(btn => {
        btn.addEventListener('click', () => showSection(btn.dataset.jump));
    });

    // Overview
    async function loadDashboard() {
        try {
            const d = await PP.request('/api/students/dashboard');
            const pct = d.profileCompletion ?? 0;
            document.getElementById('completion-pct').textContent = `${pct}%`;
            document.getElementById('completion-bar').style.width = `${pct}%`;
            document.getElementById('resume-cta-btn').innerHTML = d.hasResume
                ? '<i class="bi bi-file-earmark-check me-1"></i>Update Resume'
                : '<i class="bi bi-upload me-1"></i>Upload Resume';
            document.getElementById('st-available').textContent = d.availableJobs ?? 0;
            document.getElementById('st-eligible').textContent = d.eligibleJobs ?? 0;
            document.getElementById('st-applied').textContent = d.appliedJobs ?? 0;
            document.getElementById('st-shortlisted').textContent = d.shortlistedJobs ?? 0;
            document.getElementById('st-selected').textContent = d.selectedJobs ?? 0;

            const badge = document.getElementById('notif-badge');
            if ((d.unreadNotifications ?? 0) > 0) {
                badge.textContent = d.unreadNotifications;
                badge.classList.remove('d-none');
            } else {
                badge.classList.add('d-none');
            }

            const tbody = document.getElementById('overview-recent-apps');
            const apps = d.recentApplications || [];
            if (!apps.length) {
                tbody.innerHTML = '<tr><td colspan="5" class="text-center text-muted py-4">No applications yet. Browse jobs to apply!</td></tr>';
            } else {
                tbody.innerHTML = apps.map(a => `
                    <tr>
                        <th>${PP.escapeHtml(a.jobTitle)}</th>
                        <td data-label="Company">${PP.escapeHtml(a.companyName)}</td>
                        <td data-label="Package">${a.packageLpa ? PP.escapeHtml(a.packageLpa) + ' LPA' : '—'}</td>
                        <td data-label="Applied On">${PP.formatDate(a.appliedAt)}</td>
                        <td data-label="Status">${PP.statusBadge(a.status)}</td>
                    </tr>
                `).join('');
            }
        } catch (err) {
            PP.showToast(err.message, 'error');
        }
    }

    // Jobs
    async function loadJobs() {
        try {
            allJobs = await PP.request('/api/students/jobs');
            renderJobs();
        } catch (err) {
            PP.showToast(err.message, 'error');
        }
    }

    function renderJobs() {
        const search = document.getElementById('job-search').value.trim().toLowerCase();
        const type = document.getElementById('job-type-filter').value;
        const eligibleOnly = document.getElementById('eligible-only').checked;

        const filtered = allJobs.filter(j => {
            if (type && j.jobType !== type) return false;
            if (eligibleOnly && !j.eligible) return false;
            if (search) {
                const hay = [j.title, j.companyName, j.location, j.requiredSkills, j.eligibleDepartments].join(' ').toLowerCase();
                if (!hay.includes(search)) return false;
            }
            return true;
        });

        const grid = document.getElementById('jobs-grid');
        if (!filtered.length) {
            grid.innerHTML = `<div class="col-12"><div class="pp-card pp-empty"><i class="bi bi-briefcase"></i><div>No matching jobs found.</div></div></div>`;
            return;
        }

        grid.innerHTML = filtered.map(j => {
            const reasonsHtml = (!j.eligible && j.eligibilityReasons?.length)
                ? `<ul class="small text-danger mb-2 ps-3">${j.eligibilityReasons.map(r => `<li>${PP.escapeHtml(r)}</li>`).join('')}</ul>`
                : '';

            let actionHtml = '';
            if (j.alreadyApplied) {
                actionHtml = '<button class="btn btn-sm btn-outline-success" disabled><i class="bi bi-check2 me-1"></i>Applied</button>';
            } else if (j.eligible) {
                actionHtml = `<button class="btn btn-sm btn-primary apply-job-btn" data-id="${j.id}">Apply Now</button>`;
            } else {
                actionHtml = '<button class="btn btn-sm btn-outline-secondary" disabled>Not Eligible</button>';
            }

            return `
                <div class="col-md-6 col-xl-4">
                    <div class="pp-card pp-card-hover p-4 h-100 d-flex flex-column">
                        <div class="d-flex justify-content-between align-items-start gap-2 mb-2">
                            <div>
                                <div class="small fw-semibold text-primary">${PP.escapeHtml(j.companyName)}</div>
                                <h3 class="h6 fw-bold mb-0">${PP.escapeHtml(j.title)}</h3>
                            </div>
                            <span class="pp-badge ${j.eligible ? 'pp-badge-success' : 'pp-badge-warning'}">
                                ${j.eligible ? '<i class="bi bi-check-circle"></i> Eligible' : 'Not Eligible'}
                            </span>
                        </div>
                        <div class="d-flex flex-wrap gap-2 small text-secondary mb-2">
                            <span><i class="bi bi-geo-alt me-1"></i>${PP.escapeHtml(j.location || 'TBD')}</span>
                            <span><i class="bi bi-cash-stack me-1"></i>${j.packageLpa ? PP.escapeHtml(j.packageLpa) + ' LPA' : 'Disclosed later'}</span>
                            <span><i class="bi bi-clock me-1"></i>${PP.escapeHtml(String(j.jobType || '').replace('_', ' '))}</span>
                        </div>
                        <p class="small text-secondary mb-2">${PP.escapeHtml(j.description || 'No description provided.')}</p>
                        <div class="small text-muted mb-2">
                            ${j.minCgpa != null ? `<span class="me-2">Min CGPA: <strong>${PP.escapeHtml(j.minCgpa)}</strong></span>` : ''}
                            ${j.eligibleDepartments ? `<span class="me-2">Depts: <strong>${PP.escapeHtml(j.eligibleDepartments)}</strong></span>` : ''}
                            ${j.graduationYear ? `<span>Batch: <strong>${PP.escapeHtml(j.graduationYear)}</strong></span>` : ''}
                        </div>
                        ${j.requiredSkills ? `<div class="small mb-2"><span class="text-muted">Skills:</span> ${PP.escapeHtml(j.requiredSkills)}</div>` : ''}
                        ${reasonsHtml}
                        <div class="mt-auto pt-3 border-top d-flex justify-content-between align-items-center">
                            <span class="small text-muted">Deadline: ${PP.formatDate(j.deadline)}</span>
                            ${actionHtml}
                        </div>
                    </div>
                </div>
            `;
        }).join('');

        grid.querySelectorAll('.apply-job-btn').forEach(btn => {
            btn.addEventListener('click', () => {
                const job = allJobs.find(x => x.id === Number(btn.dataset.id));
                if (!job) return;
                selectedJobId = job.id;
                document.getElementById('applyModalTitle').textContent = `Apply: ${job.title}`;
                document.getElementById('apply-job-summary').innerHTML = `
                    <strong>${PP.escapeHtml(job.companyName)}</strong> &bull; ${PP.escapeHtml(job.location || 'TBD')}
                    ${job.packageLpa ? ` &bull; ${PP.escapeHtml(job.packageLpa)} LPA` : ''}
                `;
                document.getElementById('apply-cover-note').value = '';
                applyModal.show();
            });
        });
    }

    document.getElementById('job-search').addEventListener('input', renderJobs);
    document.getElementById('job-type-filter').addEventListener('change', renderJobs);
    document.getElementById('eligible-only').addEventListener('change', renderJobs);

    document.getElementById('confirm-apply-btn').addEventListener('click', async () => {
        if (!selectedJobId) return;
        const btn = document.getElementById('confirm-apply-btn');
        btn.disabled = true;
        try {
            await PP.request('/api/students/applications', {
                method: 'POST',
                body: JSON.stringify({
                    jobId: selectedJobId,
                    coverNote: PP.blankToNull(document.getElementById('apply-cover-note').value)
                })
            });
            applyModal.hide();
            PP.showToast('Application submitted successfully!', 'success');
            await loadJobs();
            loadDashboard();
        } catch (err) {
            PP.showToast(err.message, 'error');
        } finally {
            btn.disabled = false;
        }
    });

    // Applications
    async function loadApplications() {
        try {
            allApps = await PP.request('/api/students/applications');
            renderApplications();
        } catch (err) {
            PP.showToast(err.message, 'error');
        }
    }

    function renderApplications() {
        const statusFilter = document.getElementById('app-status-filter').value;
        const filtered = allApps.filter(a => !statusFilter || a.status === statusFilter);
        const tbody = document.getElementById('apps-table-body');
        if (!filtered.length) {
            tbody.innerHTML = '<tr><td colspan="7" class="text-center text-muted py-4">No applications found.</td></tr>';
            return;
        }
        tbody.innerHTML = filtered.map(a => `
            <tr>
                <th>${PP.escapeHtml(a.jobTitle)}</th>
                <td data-label="Company">${PP.escapeHtml(a.companyName)}</td>
                <td data-label="Package">${a.packageLpa ? PP.escapeHtml(a.packageLpa) + ' LPA' : '—'}</td>
                <td data-label="Applied On">${PP.formatDate(a.appliedAt)}</td>
                <td data-label="Status">${PP.statusBadge(a.status)}</td>
                <td data-label="Remarks">${PP.escapeHtml(a.adminRemarks || '—')}</td>
                <td data-label="Action">
                    ${a.status === 'APPLIED'
                        ? `<button class="btn btn-sm btn-outline-danger withdraw-btn" data-id="${a.id}">Withdraw</button>`
                        : '<span class="small text-muted">—</span>'}
                </td>
            </tr>
        `).join('');

        tbody.querySelectorAll('.withdraw-btn').forEach(btn => {
            btn.addEventListener('click', async () => {
                if (!confirm('Withdraw this application?')) return;
                try {
                    await PP.request(`/api/students/applications/${btn.dataset.id}`, { method: 'DELETE' });
                    PP.showToast('Application withdrawn', 'success');
                    loadApplications();
                    loadDashboard();
                } catch (err) {
                    PP.showToast(err.message, 'error');
                }
            });
        });
    }

    document.getElementById('app-status-filter').addEventListener('change', renderApplications);

    // Profile
    async function loadProfile() {
        try {
            const p = await PP.request('/api/students/profile');
            document.getElementById('profile-readonly-meta').textContent =
                `Register No: ${p.registerNumber} • ${p.collegeName} • ${p.email}`;
            const setVal = (id, val) => { document.getElementById(id).value = val ?? ''; };
            setVal('p-fullName', p.fullName);
            setVal('p-mobileNumber', p.mobileNumber);
            setVal('p-dateOfBirth', p.dateOfBirth);
            setVal('p-gender', p.gender);
            setVal('p-city', p.city);
            setVal('p-degree', p.degree);
            setVal('p-department', p.department);
            setVal('p-currentSemester', p.currentSemester);
            setVal('p-admissionYear', p.admissionYear);
            setVal('p-graduationYear', p.graduationYear);
            setVal('p-cgpa', p.cgpa);
            setVal('p-activeBacklogs', p.activeBacklogs);
            setVal('p-tenthPercentage', p.tenthPercentage);
            setVal('p-tenthBoard', p.tenthBoard);
            setVal('p-twelfthPercentage', p.twelfthPercentage);
            setVal('p-twelfthBoard', p.twelfthBoard);
            setVal('p-arrearHistory', p.arrearHistory);
            setVal('p-educationGapYears', p.educationGapYears);
            setVal('p-linkedInUrl', p.linkedInUrl);
            setVal('p-githubUrl', p.githubUrl);
            setVal('p-skills', p.skills);
            setVal('p-certifications', p.certifications);
        } catch (err) {
            PP.showToast(err.message, 'error');
        }
    }

    document.getElementById('profile-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const num = (id) => {
            const v = document.getElementById(id).value;
            return v === '' ? null : Number(v);
        };
        const body = {
            fullName: document.getElementById('p-fullName').value.trim(),
            mobileNumber: PP.blankToNull(document.getElementById('p-mobileNumber').value),
            dateOfBirth: PP.blankToNull(document.getElementById('p-dateOfBirth').value),
            gender: PP.blankToNull(document.getElementById('p-gender').value),
            city: PP.blankToNull(document.getElementById('p-city').value),
            degree: PP.blankToNull(document.getElementById('p-degree').value),
            department: PP.blankToNull(document.getElementById('p-department').value),
            currentSemester: num('p-currentSemester'),
            admissionYear: num('p-admissionYear'),
            graduationYear: num('p-graduationYear'),
            cgpa: num('p-cgpa'),
            activeBacklogs: num('p-activeBacklogs'),
            tenthPercentage: num('p-tenthPercentage'),
            tenthBoard: PP.blankToNull(document.getElementById('p-tenthBoard').value),
            twelfthPercentage: num('p-twelfthPercentage'),
            twelfthBoard: PP.blankToNull(document.getElementById('p-twelfthBoard').value),
            arrearHistory: num('p-arrearHistory'),
            educationGapYears: num('p-educationGapYears'),
            linkedInUrl: PP.blankToNull(document.getElementById('p-linkedInUrl').value),
            githubUrl: PP.blankToNull(document.getElementById('p-githubUrl').value),
            skills: PP.blankToNull(document.getElementById('p-skills').value),
            certifications: PP.blankToNull(document.getElementById('p-certifications').value)
        };
        const btn = document.getElementById('save-profile-btn');
        btn.disabled = true;
        try {
            const updated = await PP.request('/api/students/profile', {
                method: 'PUT',
                body: JSON.stringify(body)
            });
            document.getElementById('sidebar-user-name').textContent = updated.fullName;
            PP.showToast('Profile updated successfully!', 'success');
            loadDashboard();
        } catch (err) {
            PP.showToast(err.message, 'error');
        } finally {
            btn.disabled = false;
        }
    });

    // Resume
    const dropzone = document.getElementById('resume-dropzone');
    const fileInput = document.getElementById('resume-file-input');
    const uploadBtn = document.getElementById('upload-resume-btn');
    const fileLabel = document.getElementById('selected-file-label');

    function setSelectedFile(file) {
        if (!file) return;
        const ext = file.name.split('.').pop().toLowerCase();
        if (!['pdf', 'doc', 'docx'].includes(ext)) {
            PP.showToast('Only PDF, DOC, and DOCX files are allowed.', 'error');
            return;
        }
        if (file.size > 5 * 1024 * 1024) {
            PP.showToast('File size must be under 5 MB.', 'error');
            return;
        }
        selectedFile = file;
        fileLabel.textContent = `Selected: ${file.name} (${PP.formatBytes(file.size)})`;
        uploadBtn.disabled = false;
    }

    document.getElementById('choose-resume-btn').addEventListener('click', () => fileInput.click());
    fileInput.addEventListener('change', (e) => setSelectedFile(e.target.files[0]));
    dropzone.addEventListener('dragover', (e) => { e.preventDefault(); dropzone.classList.add('dragover'); });
    dropzone.addEventListener('dragleave', () => dropzone.classList.remove('dragover'));
    dropzone.addEventListener('drop', (e) => {
        e.preventDefault();
        dropzone.classList.remove('dragover');
        setSelectedFile(e.dataTransfer.files[0]);
    });

    uploadBtn.addEventListener('click', async () => {
        if (!selectedFile) return;
        const fd = new FormData();
        fd.append('file', selectedFile);
        uploadBtn.disabled = true;
        uploadBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Uploading...';
        try {
            await PP.request('/api/students/resume', { method: 'POST', body: fd });
            selectedFile = null;
            fileInput.value = '';
            fileLabel.textContent = '';
            PP.showToast('Resume uploaded successfully!', 'success');
            loadResume();
            loadDashboard();
        } catch (err) {
            PP.showToast(err.message, 'error');
        } finally {
            uploadBtn.disabled = true;
            uploadBtn.innerHTML = '<i class="bi bi-upload me-1"></i>Upload Resume';
        }
    });

    async function loadResume() {
        const box = document.getElementById('current-resume-box');
        try {
            const r = await PP.request('/api/students/resume');
            box.innerHTML = `
                <div class="d-flex align-items-start gap-3 p-3 rounded-3 bg-light border">
                    <i class="bi bi-file-earmark-pdf-fill fs-1 text-danger"></i>
                    <div class="min-w-0 flex-grow-1">
                        <div class="fw-bold text-truncate">${PP.escapeHtml(r.originalFileName)}</div>
                        <div class="small text-muted">${PP.formatBytes(r.fileSizeBytes)} &bull; ${PP.escapeHtml(r.storageType)} storage</div>
                        <div class="small text-muted mb-3">Uploaded: ${PP.formatDateTime(r.uploadedAt)}</div>
                        <button type="button" class="btn btn-sm btn-primary" id="download-my-resume-btn">
                            <i class="bi bi-download me-1"></i>Download Resume
                        </button>
                    </div>
                </div>
            `;
            document.getElementById('download-my-resume-btn').addEventListener('click', () => {
                PP.downloadFile('/api/students/resume/download', r.originalFileName)
                    .catch(err => PP.showToast(err.message, 'error'));
            });
        } catch {
            box.innerHTML = '<div class="pp-empty"><i class="bi bi-file-earmark-x"></i><div class="small">No resume uploaded yet.</div></div>';
        }
    }

    // Notifications
    async function loadNotifications() {
        const list = document.getElementById('notifications-list');
        try {
            const items = await PP.request('/api/students/notifications');
            if (!items.length) {
                list.innerHTML = '<div class="pp-card pp-empty"><i class="bi bi-bell-slash"></i><div class="small">No notifications yet.</div></div>';
                return;
            }
            list.innerHTML = items.map(n => `
                <div class="pp-notif-item ${n.isRead ? '' : 'unread'}">
                    <div>
                        <div class="d-flex align-items-center gap-2 mb-1">
                            <span class="pp-badge pp-badge-info">${PP.escapeHtml(n.type)}</span>
                            <span class="small text-muted">${PP.formatDateTime(n.createdAt)}</span>
                        </div>
                        <div class="fw-bold small">${PP.escapeHtml(n.title)}</div>
                        <div class="small text-secondary">${PP.escapeHtml(n.message)}</div>
                    </div>
                    ${n.isRead ? '' : `<button class="btn btn-sm btn-outline-primary mark-read-btn" data-id="${n.id}">Mark read</button>`}
                </div>
            `).join('');

            list.querySelectorAll('.mark-read-btn').forEach(btn => {
                btn.addEventListener('click', async () => {
                    try {
                        await PP.request(`/api/students/notifications/${btn.dataset.id}/read`, { method: 'PATCH' });
                        loadNotifications();
                        loadDashboard();
                    } catch (err) {
                        PP.showToast(err.message, 'error');
                    }
                });
            });
        } catch (err) {
            PP.showToast(err.message, 'error');
        }
    }

    document.getElementById('mark-all-read-btn').addEventListener('click', async () => {
        try {
            await PP.request('/api/students/notifications/read-all', { method: 'PATCH' });
            PP.showToast('All notifications marked as read', 'success');
            loadNotifications();
            loadDashboard();
        } catch (err) {
            PP.showToast(err.message, 'error');
        }
    });

    // Student Change Password
    document.getElementById('student-password-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const currentPassword = document.getElementById('sp-current').value;
        const newPassword = document.getElementById('sp-new').value;
        const confirmNewPassword = document.getElementById('sp-confirm').value;
        if (!currentPassword || newPassword.length < 8) {
            PP.showToast('Enter your current password and a new password (min 8 chars).', 'error');
            return;
        }
        if (newPassword !== confirmNewPassword) {
            PP.showToast('New password and confirm password do not match.', 'error');
            return;
        }
        const btn = document.getElementById('student-pw-btn');
        btn.disabled = true;
        try {
            const res = await PP.request('/api/students/change-password', {
                method: 'POST',
                body: JSON.stringify({ currentPassword, newPassword, confirmNewPassword })
            });
            document.getElementById('student-password-form').reset();
            PP.showToast(res.message || 'Password updated successfully!', 'success');
        } catch (err) {
            PP.showToast(err.message, 'error');
        } finally {
            btn.disabled = false;
        }
    });

    // Initial load
    loadDashboard();
})();
