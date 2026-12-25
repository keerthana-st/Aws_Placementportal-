(() => {
    const session = PP.requireAuth('ROLE_ADMIN');
    if (!session) return;

    document.getElementById('sidebar-admin-name').textContent = session.name || 'Admin';
    document.getElementById('sidebar-admin-email').textContent = session.email || '';

    let cachedCompanies = [];
    let cachedDrives = [];
    let cachedJobs = [];

    const studentModal = new bootstrap.Modal(document.getElementById('studentModal'));
    const editStudentModal = new bootstrap.Modal(document.getElementById('editStudentModal'));
    const companyModal = new bootstrap.Modal(document.getElementById('companyModal'));
    const driveModal = new bootstrap.Modal(document.getElementById('driveModal'));
    const jobModal = new bootstrap.Modal(document.getElementById('jobModal'));
    const appStatusModal = new bootstrap.Modal(document.getElementById('appStatusModal'));

    const sectionMeta = {
        overview: ['Overview', 'Placement cell analytics & management'],
        students: ['Students', 'Search, review, activate/deactivate, or manage student records'],
        companies: ['Companies', 'Manage recruiting partners'],
        drives: ['Placement Drives', 'Organize campus recruitment events'],
        jobs: ['Jobs', 'Create openings and configure eligibility rules'],
        applications: ['Applications', 'Review candidates and update recruitment statuses'],
        announcements: ['Announcements', 'Broadcast placement updates to students'],
        security: ['Security', 'Manage your administrator account password']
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
        const [title, sub] = sectionMeta[name] || ['Admin', ''];
        document.getElementById('page-title').textContent = title;
        document.getElementById('page-subtitle').textContent = sub;
        closeSidebar();

        if (name === 'overview') loadOverview();
        if (name === 'students') loadStudents();
        if (name === 'companies') loadCompanies();
        if (name === 'drives') loadDrives();
        if (name === 'jobs') loadJobs();
        if (name === 'applications') { populateAppFilters().then(loadApplications); }
        if (name === 'announcements') loadNotifications();
    }

    document.querySelectorAll('.pp-nav-btn').forEach(btn => btn.addEventListener('click', () => showSection(btn.dataset.section)));
    document.querySelectorAll('[data-jump]').forEach(btn => btn.addEventListener('click', () => showSection(btn.dataset.jump)));

    // Overview
    async function loadOverview() {
        try {
            const d = await PP.request('/api/admin/dashboard');
            document.getElementById('ad-total-students').textContent = d.totalStudents ?? 0;
            document.getElementById('ad-student-split').textContent = `${d.activeStudents ?? 0} active / ${d.inactiveStudents ?? 0} inactive`;
            document.getElementById('ad-total-companies').textContent = d.totalCompanies ?? 0;
            document.getElementById('ad-company-split').textContent = `${d.activeCompanies ?? 0} active`;
            document.getElementById('ad-active-jobs').textContent = d.activeJobs ?? 0;
            document.getElementById('ad-job-split').textContent = `${d.totalJobs ?? 0} total`;
            document.getElementById('ad-total-apps').textContent = d.totalApplications ?? 0;
            document.getElementById('ad-shortlisted-split').textContent = `${d.shortlistedApplications ?? 0} shortlisted`;
            document.getElementById('ad-placed').textContent = d.placedStudents ?? 0;
            document.getElementById('ad-rate').textContent = `${d.placementRate ?? 0}%`;

            const totalApps = Math.max(d.totalApplications || 0, 1);
            const statusEntries = Object.entries(d.applicationsByStatus || {});
            const colorMap = {
                APPLIED: 'bg-info', SHORTLISTED: 'bg-primary',
                INTERVIEW_SCHEDULED: 'bg-warning', SELECTED: 'bg-success',
                REJECTED: 'bg-danger', WITHDRAWN: 'bg-secondary'
            };
            document.getElementById('ad-status-bars').innerHTML = statusEntries.map(([k, v]) => {
                const pct = d.totalApplications ? Math.round((v * 100) / totalApps) : 0;
                return `
                    <div>
                        <div class="d-flex justify-content-between small mb-1">
                            <span class="fw-semibold">${PP.escapeHtml(k.replace(/_/g, ' '))}</span>
                            <span class="text-muted">${v} (${pct}%)</span>
                        </div>
                        <div class="progress" style="height:8px;">
                            <div class="progress-bar ${colorMap[k] || 'bg-primary'}" style="width:${pct}%"></div>
                        </div>
                    </div>
                `;
            }).join('');

            const deptEntries = Object.entries(d.studentsByDepartment || {});
            const totalStu = Math.max(d.totalStudents || 0, 1);
            document.getElementById('ad-dept-bars').innerHTML = deptEntries.length
                ? deptEntries.map(([dept, count]) => {
                    const pct = Math.round((count * 100) / totalStu);
                    return `
                        <div class="d-flex align-items-center gap-3 small">
                            <span class="fw-semibold" style="width:90px;">${PP.escapeHtml(dept)}</span>
                            <div class="progress flex-grow-1" style="height:8px;">
                                <div class="progress-bar bg-primary" style="width:${pct}%"></div>
                            </div>
                            <span class="text-muted" style="width:50px;text-align:right;">${count}</span>
                        </div>
                    `;
                }).join('')
                : '<div class="text-muted small">No students registered yet.</div>';

            const tbody = document.getElementById('ad-recent-apps');
            const recent = d.recentApplications || [];
            tbody.innerHTML = recent.length
                ? recent.map(a => `
                    <tr>
                        <th>${PP.escapeHtml(a.studentName)}</th>
                        <td data-label="Department">${PP.escapeHtml(a.department || '—')}</td>
                        <td data-label="Job Role">${PP.escapeHtml(a.jobTitle)}</td>
                        <td data-label="Company">${PP.escapeHtml(a.companyName)}</td>
                        <td data-label="Applied On">${PP.formatDate(a.appliedAt)}</td>
                        <td data-label="Status">${PP.statusBadge(a.status)}</td>
                    </tr>
                `).join('')
                : '<tr><td colspan="6" class="text-center text-muted py-4">No applications yet.</td></tr>';
        } catch (err) {
            PP.showToast(err.message, 'error');
        }
    }

    // Students
    async function loadStudents() {
        const params = new URLSearchParams();
        const search = document.getElementById('stu-search').value.trim();
        const dept = document.getElementById('stu-dept').value.trim();
        const active = document.getElementById('stu-active').value;
        if (search) params.set('search', search);
        if (dept) params.set('department', dept);
        if (active) params.set('active', active);

        try {
            const list = await PP.request(`/api/admin/students?${params.toString()}`);
            const tbody = document.getElementById('students-tbody');
            if (!list.length) {
                tbody.innerHTML = '<tr><td colspan="7" class="text-center text-muted py-4">No students found.</td></tr>';
                return;
            }
            tbody.innerHTML = list.map(s => `
                <tr>
                    <th>${PP.escapeHtml(s.fullName)}</th>
                    <td data-label="Register No">${PP.escapeHtml(s.registerNumber)}</td>
                    <td data-label="Email">${PP.escapeHtml(s.email)}</td>
                    <td data-label="Dept">${PP.escapeHtml(s.department || '—')}</td>
                    <td data-label="CGPA">${s.cgpa ?? '—'}</td>
                    <td data-label="Status">${PP.statusBadge(s.active ? 'ACTIVE' : 'INACTIVE')}</td>
                    <td data-label="Actions">
                        <div class="d-flex flex-wrap gap-1 justify-content-end">
                            <button class="btn btn-sm btn-outline-primary stu-view-btn" data-id="${s.id}" title="View"><i class="bi bi-eye"></i></button>
                            <button class="btn btn-sm btn-outline-info stu-edit-btn" data-id="${s.id}" title="Edit"><i class="bi bi-pencil"></i></button>
                            ${s.resumeFileName ? `<button class="btn btn-sm btn-outline-secondary stu-res-btn" data-id="${s.id}" data-name="${PP.escapeHtml(s.resumeFileName)}" title="Download Resume"><i class="bi bi-download"></i></button>` : ''}
                            <button class="btn btn-sm btn-outline-${s.active ? 'warning' : 'success'} stu-toggle-btn" data-id="${s.id}" data-active="${!s.active}" title="${s.active ? 'Deactivate' : 'Activate'}">
                                <i class="bi bi-${s.active ? 'pause-circle' : 'check-circle'}"></i>
                            </button>
                            <button class="btn btn-sm btn-outline-danger stu-del-btn" data-id="${s.id}" title="Delete"><i class="bi bi-trash"></i></button>
                        </div>
                    </td>
                </tr>
            `).join('');

            tbody.querySelectorAll('.stu-view-btn').forEach(btn => btn.addEventListener('click', async () => {
                try {
                    const s = await PP.request(`/api/admin/students/${btn.dataset.id}`);
                    document.getElementById('student-modal-body').innerHTML = `
                        <div class="row g-3 small">
                            <div class="col-md-6"><strong>Full Name:</strong> ${PP.escapeHtml(s.fullName)}</div>
                            <div class="col-md-6"><strong>Register No:</strong> ${PP.escapeHtml(s.registerNumber)}</div>
                            <div class="col-md-6"><strong>Email:</strong> ${PP.escapeHtml(s.email)}</div>
                            <div class="col-md-6"><strong>Mobile:</strong> ${PP.escapeHtml(s.mobileNumber)}</div>
                            <div class="col-md-6"><strong>College:</strong> ${PP.escapeHtml(s.collegeName)}</div>
                            <div class="col-md-6"><strong>Degree / Dept:</strong> ${PP.escapeHtml(s.degree || '—')} / ${PP.escapeHtml(s.department || '—')}</div>
                            <div class="col-md-4"><strong>Batch:</strong> ${s.admissionYear ?? '—'}–${s.graduationYear ?? '—'}</div>
                            <div class="col-md-4"><strong>CGPA:</strong> ${s.cgpa ?? '—'}</div>
                            <div class="col-md-4"><strong>Active Backlogs:</strong> ${s.activeBacklogs ?? 0}</div>
                            <div class="col-md-6"><strong>10th %:</strong> ${s.tenthPercentage ?? '—'} (${PP.escapeHtml(s.tenthBoard || '—')})</div>
                            <div class="col-md-6"><strong>12th %:</strong> ${s.twelfthPercentage ?? '—'} (${PP.escapeHtml(s.twelfthBoard || '—')})</div>
                            <div class="col-12"><strong>Skills:</strong> ${PP.escapeHtml(s.skills || '—')}</div>
                            <div class="col-12"><strong>Certifications:</strong> ${PP.escapeHtml(s.certifications || '—')}</div>
                            <div class="col-md-6"><strong>LinkedIn:</strong> ${s.linkedInUrl ? `<a href="${PP.escapeHtml(s.linkedInUrl)}" target="_blank" rel="noopener">Open</a>` : '—'}</div>
                            <div class="col-md-6"><strong>GitHub:</strong> ${s.githubUrl ? `<a href="${PP.escapeHtml(s.githubUrl)}" target="_blank" rel="noopener">Open</a>` : '—'}</div>
                            <div class="col-12"><strong>Resume:</strong> ${PP.escapeHtml(s.resumeFileName || 'Not uploaded')}</div>
                        </div>
                    `;
                    studentModal.show();
                } catch (err) { PP.showToast(err.message, 'error'); }
            }));

            tbody.querySelectorAll('.stu-edit-btn').forEach(btn => btn.addEventListener('click', async () => {
                try {
                    const s = await PP.request(`/api/admin/students/${btn.dataset.id}`);
                    document.getElementById('es-id').value = s.id;
                    document.getElementById('es-fullName').value = s.fullName || '';
                    document.getElementById('es-mobileNumber').value = s.mobileNumber || '';
                    document.getElementById('es-degree').value = s.degree || '';
                    document.getElementById('es-department').value = s.department || '';
                    document.getElementById('es-city').value = s.city || '';
                    document.getElementById('es-admissionYear').value = s.admissionYear ?? '';
                    document.getElementById('es-graduationYear').value = s.graduationYear ?? '';
                    document.getElementById('es-cgpa').value = s.cgpa ?? '';
                    document.getElementById('es-activeBacklogs').value = s.activeBacklogs ?? '';
                    document.getElementById('es-tenthPercentage').value = s.tenthPercentage ?? '';
                    document.getElementById('es-twelfthPercentage').value = s.twelfthPercentage ?? '';
                    document.getElementById('es-currentSemester').value = s.currentSemester ?? '';
                    document.getElementById('es-skills').value = s.skills || '';
                    document.getElementById('es-certifications').value = s.certifications || '';
                    editStudentModal.show();
                } catch (err) { PP.showToast(err.message, 'error'); }
            }));

            tbody.querySelectorAll('.stu-res-btn').forEach(btn => btn.addEventListener('click', () => {
                PP.downloadFile(`/api/admin/students/${btn.dataset.id}/resume/download`, btn.dataset.name)
                    .catch(err => PP.showToast(err.message, 'error'));
            }));

            tbody.querySelectorAll('.stu-toggle-btn').forEach(btn => btn.addEventListener('click', async () => {
                const nextActive = btn.dataset.active === 'true';
                try {
                    await PP.request(`/api/admin/students/${btn.dataset.id}/status`, {
                        method: 'PATCH',
                        body: JSON.stringify({ active: nextActive })
                    });
                    PP.showToast(`Student ${nextActive ? 'activated' : 'deactivated'}`, 'success');
                    loadStudents();
                    loadOverview();
                } catch (err) { PP.showToast(err.message, 'error'); }
            }));

            tbody.querySelectorAll('.stu-del-btn').forEach(btn => btn.addEventListener('click', async () => {
                if (!confirm('Delete this student permanently? (Students with SELECTED status are protected.)')) return;
                try {
                    await PP.request(`/api/admin/students/${btn.dataset.id}`, { method: 'DELETE' });
                    PP.showToast('Student deleted', 'success');
                    loadStudents();
                    loadOverview();
                } catch (err) { PP.showToast(err.message, 'error'); }
            }));
        } catch (err) {
            PP.showToast(err.message, 'error');
        }
    }

    document.getElementById('stu-filter-btn').addEventListener('click', loadStudents);
    document.getElementById('stu-search').addEventListener('keydown', (e) => { if (e.key === 'Enter') loadStudents(); });

    document.getElementById('stu-export-btn').addEventListener('click', () => {
        const params = new URLSearchParams();
        const search = document.getElementById('stu-search').value.trim();
        const dept = document.getElementById('stu-dept').value.trim();
        const active = document.getElementById('stu-active').value;
        if (search) params.set('search', search);
        if (dept) params.set('department', dept);
        if (active) params.set('active', active);
        PP.downloadFile(`/api/admin/students/export?${params.toString()}`, 'students.csv')
            .catch(err => PP.showToast(err.message, 'error'));
    });

    document.getElementById('edit-student-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const id = document.getElementById('es-id').value;
        const num = (elId) => {
            const v = document.getElementById(elId).value;
            return v === '' ? null : Number(v);
        };
        const body = {
            fullName: document.getElementById('es-fullName').value.trim(),
            mobileNumber: PP.blankToNull(document.getElementById('es-mobileNumber').value),
            degree: PP.blankToNull(document.getElementById('es-degree').value),
            department: PP.blankToNull(document.getElementById('es-department').value),
            city: PP.blankToNull(document.getElementById('es-city').value),
            admissionYear: num('es-admissionYear'),
            graduationYear: num('es-graduationYear'),
            cgpa: num('es-cgpa'),
            activeBacklogs: num('es-activeBacklogs'),
            tenthPercentage: num('es-tenthPercentage'),
            twelfthPercentage: num('es-twelfthPercentage'),
            currentSemester: num('es-currentSemester'),
            skills: PP.blankToNull(document.getElementById('es-skills').value),
            certifications: PP.blankToNull(document.getElementById('es-certifications').value)
        };
        try {
            await PP.request(`/api/admin/students/${id}`, {
                method: 'PUT',
                body: JSON.stringify(body)
            });
            editStudentModal.hide();
            PP.showToast('Student updated successfully!', 'success');
            loadStudents();
        } catch (err) { PP.showToast(err.message, 'error'); }
    });

    // Companies
    async function loadCompanies() {
        try {
            cachedCompanies = await PP.request('/api/admin/companies');
            renderCompanies();
        } catch (err) { PP.showToast(err.message, 'error'); }
    }

    function renderCompanies() {
        const search = document.getElementById('comp-search').value.trim().toLowerCase();
        const list = cachedCompanies.filter(c => !search || [c.name, c.industry, c.location].join(' ').toLowerCase().includes(search));
        const tbody = document.getElementById('companies-tbody');
        if (!list.length) {
            tbody.innerHTML = '<tr><td colspan="7" class="text-center text-muted py-4">No companies yet.</td></tr>';
            return;
        }
        tbody.innerHTML = list.map(c => `
            <tr>
                <th>${PP.escapeHtml(c.name)}</th>
                <td data-label="Industry">${PP.escapeHtml(c.industry || '—')}</td>
                <td data-label="Location">${PP.escapeHtml(c.location || '—')}</td>
                <td data-label="Contact">${PP.escapeHtml(c.contactEmail || c.contactName || '—')}</td>
                <td data-label="Jobs">${c.jobCount}</td>
                <td data-label="Status">${PP.statusBadge(c.active ? 'ACTIVE' : 'INACTIVE')}</td>
                <td data-label="Actions">
                    <div class="d-flex gap-1 justify-content-end">
                        <button class="btn btn-sm btn-outline-primary c-edit-btn" data-id="${c.id}"><i class="bi bi-pencil"></i></button>
                        <button class="btn btn-sm btn-outline-${c.active ? 'warning' : 'success'} c-toggle-btn" data-id="${c.id}" data-active="${!c.active}"><i class="bi bi-${c.active ? 'pause' : 'play'}"></i></button>
                        <button class="btn btn-sm btn-outline-danger c-del-btn" data-id="${c.id}"><i class="bi bi-trash"></i></button>
                    </div>
                </td>
            </tr>
        `).join('');

        tbody.querySelectorAll('.c-edit-btn').forEach(btn => btn.addEventListener('click', () => {
            const c = cachedCompanies.find(x => x.id === Number(btn.dataset.id));
            if (!c) return;
            document.getElementById('companyModalTitle').textContent = 'Edit Company';
            document.getElementById('c-id').value = c.id;
            document.getElementById('c-name').value = c.name || '';
            document.getElementById('c-industry').value = c.industry || '';
            document.getElementById('c-location').value = c.location || '';
            document.getElementById('c-website').value = c.website || '';
            document.getElementById('c-contactName').value = c.contactName || '';
            document.getElementById('c-contactEmail').value = c.contactEmail || '';
            document.getElementById('c-contactPhone').value = c.contactPhone || '';
            document.getElementById('c-description').value = c.description || '';
            companyModal.show();
        }));

        tbody.querySelectorAll('.c-toggle-btn').forEach(btn => btn.addEventListener('click', async () => {
            try {
                await PP.request(`/api/admin/companies/${btn.dataset.id}/status`, {
                    method: 'PATCH', body: JSON.stringify({ active: btn.dataset.active === 'true' })
                });
                PP.showToast('Company status updated', 'success');
                loadCompanies();
            } catch (err) { PP.showToast(err.message, 'error'); }
        }));

        tbody.querySelectorAll('.c-del-btn').forEach(btn => btn.addEventListener('click', async () => {
            if (!confirm('Delete this company?')) return;
            try {
                await PP.request(`/api/admin/companies/${btn.dataset.id}`, { method: 'DELETE' });
                PP.showToast('Company deleted', 'success');
                loadCompanies();
            } catch (err) { PP.showToast(err.message, 'error'); }
        }));
    }

    document.getElementById('comp-search').addEventListener('input', renderCompanies);
    document.getElementById('new-company-btn').addEventListener('click', () => {
        document.getElementById('companyModalTitle').textContent = 'Add Company';
        document.getElementById('company-form').reset();
        document.getElementById('c-id').value = '';
        companyModal.show();
    });

    document.getElementById('company-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const id = document.getElementById('c-id').value;
        const body = {
            name: document.getElementById('c-name').value.trim(),
            industry: PP.blankToNull(document.getElementById('c-industry').value),
            location: PP.blankToNull(document.getElementById('c-location').value),
            website: PP.blankToNull(document.getElementById('c-website').value),
            contactName: PP.blankToNull(document.getElementById('c-contactName').value),
            contactEmail: PP.blankToNull(document.getElementById('c-contactEmail').value),
            contactPhone: PP.blankToNull(document.getElementById('c-contactPhone').value),
            description: PP.blankToNull(document.getElementById('c-description').value)
        };
        try {
            await PP.request(id ? `/api/admin/companies/${id}` : '/api/admin/companies', {
                method: id ? 'PUT' : 'POST',
                body: JSON.stringify(body)
            });
            companyModal.hide();
            PP.showToast(`Company ${id ? 'updated' : 'added'}!`, 'success');
            loadCompanies();
        } catch (err) { PP.showToast(err.message, 'error'); }
    });

    // Drives
    async function loadDrives() {
        try {
            cachedDrives = await PP.request('/api/admin/drives');
            const tbody = document.getElementById('drives-tbody');
            if (!cachedDrives.length) {
                tbody.innerHTML = '<tr><td colspan="7" class="text-center text-muted py-4">No placement drives yet.</td></tr>';
                return;
            }
            tbody.innerHTML = cachedDrives.map(d => `
                <tr>
                    <th>${PP.escapeHtml(d.title)}</th>
                    <td data-label="Academic Year">${PP.escapeHtml(d.academicYear || '—')}</td>
                    <td data-label="Date">${PP.formatDate(d.driveDate)}</td>
                    <td data-label="Venue">${PP.escapeHtml(d.venue || '—')}</td>
                    <td data-label="Jobs">${d.jobCount}</td>
                    <td data-label="Status">${PP.statusBadge(d.status)}</td>
                    <td data-label="Actions">
                        <div class="d-flex gap-1 justify-content-end">
                            <button class="btn btn-sm btn-outline-primary d-edit-btn" data-id="${d.id}"><i class="bi bi-pencil"></i></button>
                            <button class="btn btn-sm btn-outline-danger d-del-btn" data-id="${d.id}"><i class="bi bi-trash"></i></button>
                        </div>
                    </td>
                </tr>
            `).join('');

            tbody.querySelectorAll('.d-edit-btn').forEach(btn => btn.addEventListener('click', () => {
                const d = cachedDrives.find(x => x.id === Number(btn.dataset.id));
                if (!d) return;
                document.getElementById('driveModalTitle').textContent = 'Edit Placement Drive';
                document.getElementById('d-id').value = d.id;
                document.getElementById('d-title').value = d.title || '';
                document.getElementById('d-academicYear').value = d.academicYear || '';
                document.getElementById('d-driveDate').value = d.driveDate || '';
                document.getElementById('d-venue').value = d.venue || '';
                document.getElementById('d-status').value = d.status || 'UPCOMING';
                document.getElementById('d-description').value = d.description || '';
                driveModal.show();
            }));

            tbody.querySelectorAll('.d-del-btn').forEach(btn => btn.addEventListener('click', async () => {
                if (!confirm('Delete this placement drive?')) return;
                try {
                    await PP.request(`/api/admin/drives/${btn.dataset.id}`, { method: 'DELETE' });
                    PP.showToast('Drive deleted', 'success');
                    loadDrives();
                } catch (err) { PP.showToast(err.message, 'error'); }
            }));
        } catch (err) { PP.showToast(err.message, 'error'); }
    }

    document.getElementById('new-drive-btn').addEventListener('click', () => {
        document.getElementById('driveModalTitle').textContent = 'Create Placement Drive';
        document.getElementById('drive-form').reset();
        document.getElementById('d-id').value = '';
        driveModal.show();
    });

    document.getElementById('drive-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const id = document.getElementById('d-id').value;
        const body = {
            title: document.getElementById('d-title').value.trim(),
            academicYear: PP.blankToNull(document.getElementById('d-academicYear').value),
            driveDate: PP.blankToNull(document.getElementById('d-driveDate').value),
            venue: PP.blankToNull(document.getElementById('d-venue').value),
            status: document.getElementById('d-status').value,
            description: PP.blankToNull(document.getElementById('d-description').value)
        };
        try {
            await PP.request(id ? `/api/admin/drives/${id}` : '/api/admin/drives', {
                method: id ? 'PUT' : 'POST', body: JSON.stringify(body)
            });
            driveModal.hide();
            PP.showToast(`Drive ${id ? 'updated' : 'created'}!`, 'success');
            loadDrives();
        } catch (err) { PP.showToast(err.message, 'error'); }
    });

    // Jobs
    async function ensureCompaniesAndDrives() {
        cachedCompanies = await PP.request('/api/admin/companies');
        cachedDrives = await PP.request('/api/admin/drives');
        const cSel = document.getElementById('j-companyId');
        cSel.innerHTML = cachedCompanies.map(c => `<option value="${c.id}">${PP.escapeHtml(c.name)}</option>`).join('');
        const dSel = document.getElementById('j-driveId');
        dSel.innerHTML = '<option value="">None</option>' +
            cachedDrives.map(d => `<option value="${d.id}">${PP.escapeHtml(d.title)}</option>`).join('');
    }

    async function loadJobs() {
        try {
            cachedJobs = await PP.request('/api/admin/jobs');
            renderJobs();
        } catch (err) { PP.showToast(err.message, 'error'); }
    }

    function renderJobs() {
        const search = document.getElementById('ad-job-search').value.trim().toLowerCase();
        const list = cachedJobs.filter(j => !search || [j.title, j.companyName, j.eligibleDepartments].join(' ').toLowerCase().includes(search));
        const tbody = document.getElementById('jobs-tbody');
        if (!list.length) {
            tbody.innerHTML = '<tr><td colspan="9" class="text-center text-muted py-4">No jobs posted yet.</td></tr>';
            return;
        }
        tbody.innerHTML = list.map(j => `
            <tr>
                <th>${PP.escapeHtml(j.title)}</th>
                <td data-label="Company">${PP.escapeHtml(j.companyName)}</td>
                <td data-label="Type">${PP.escapeHtml(String(j.jobType).replace('_', ' '))}</td>
                <td data-label="Package">${j.packageLpa ? j.packageLpa + ' LPA' : '—'}</td>
                <td data-label="Eligibility">${j.minCgpa != null ? `≥${j.minCgpa}` : 'Any'} / ${PP.escapeHtml(j.eligibleDepartments || 'ALL')}</td>
                <td data-label="Deadline">${PP.formatDate(j.deadline)}</td>
                <td data-label="Apps">${j.applicationCount}</td>
                <td data-label="Status">${PP.statusBadge(j.active ? 'ACTIVE' : 'INACTIVE')}</td>
                <td data-label="Actions">
                    <div class="d-flex gap-1 justify-content-end">
                        <button class="btn btn-sm btn-outline-primary j-edit-btn" data-id="${j.id}"><i class="bi bi-pencil"></i></button>
                        <button class="btn btn-sm btn-outline-${j.active ? 'warning' : 'success'} j-toggle-btn" data-id="${j.id}" data-active="${!j.active}"><i class="bi bi-${j.active ? 'pause' : 'play'}"></i></button>
                        <button class="btn btn-sm btn-outline-danger j-del-btn" data-id="${j.id}"><i class="bi bi-trash"></i></button>
                    </div>
                </td>
            </tr>
        `).join('');

        tbody.querySelectorAll('.j-edit-btn').forEach(btn => btn.addEventListener('click', async () => {
            await ensureCompaniesAndDrives();
            const j = cachedJobs.find(x => x.id === Number(btn.dataset.id));
            if (!j) return;
            document.getElementById('jobModalTitle').textContent = 'Edit Job';
            document.getElementById('j-id').value = j.id;
            document.getElementById('j-companyId').value = j.companyId;
            document.getElementById('j-driveId').value = j.driveId || '';
            document.getElementById('j-title').value = j.title || '';
            document.getElementById('j-jobType').value = j.jobType || 'FULL_TIME';
            document.getElementById('j-packageLpa').value = j.packageLpa ?? '';
            document.getElementById('j-location').value = j.location || '';
            document.getElementById('j-deadline').value = j.deadline || '';
            document.getElementById('j-openings').value = j.openings ?? '';
            document.getElementById('j-minCgpa').value = j.minCgpa ?? '';
            document.getElementById('j-minTenth').value = j.minTenthPercentage ?? '';
            document.getElementById('j-minTwelfth').value = j.minTwelfthPercentage ?? '';
            document.getElementById('j-maxBacklogs').value = j.maxActiveBacklogs ?? '';
            document.getElementById('j-gradYear').value = j.graduationYear ?? '';
            document.getElementById('j-depts').value = j.eligibleDepartments || '';
            document.getElementById('j-skills').value = j.requiredSkills || '';
            document.getElementById('j-description').value = j.description || '';
            jobModal.show();
        }));

        tbody.querySelectorAll('.j-toggle-btn').forEach(btn => btn.addEventListener('click', async () => {
            try {
                await PP.request(`/api/admin/jobs/${btn.dataset.id}/status`, {
                    method: 'PATCH', body: JSON.stringify({ active: btn.dataset.active === 'true' })
                });
                PP.showToast('Job status updated', 'success');
                loadJobs();
            } catch (err) { PP.showToast(err.message, 'error'); }
        }));

        tbody.querySelectorAll('.j-del-btn').forEach(btn => btn.addEventListener('click', async () => {
            if (!confirm('Delete this job?')) return;
            try {
                await PP.request(`/api/admin/jobs/${btn.dataset.id}`, { method: 'DELETE' });
                PP.showToast('Job deleted', 'success');
                loadJobs();
            } catch (err) { PP.showToast(err.message, 'error'); }
        }));
    }

    document.getElementById('ad-job-search').addEventListener('input', renderJobs);
    document.getElementById('new-job-btn').addEventListener('click', async () => {
        try {
            await ensureCompaniesAndDrives();
            if (!cachedCompanies.length) {
                PP.showToast('Please add a company first before creating a job.', 'warning');
                return;
            }
            document.getElementById('jobModalTitle').textContent = 'Add Job';
            document.getElementById('job-form').reset();
            document.getElementById('j-id').value = '';
            jobModal.show();
        } catch (err) { PP.showToast(err.message, 'error'); }
    });

    document.getElementById('job-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const id = document.getElementById('j-id').value;
        const num = (elId) => {
            const v = document.getElementById(elId).value;
            return v === '' ? null : Number(v);
        };
        const body = {
            companyId: Number(document.getElementById('j-companyId').value),
            driveId: num('j-driveId'),
            title: document.getElementById('j-title').value.trim(),
            jobType: document.getElementById('j-jobType').value,
            packageLpa: num('j-packageLpa'),
            location: PP.blankToNull(document.getElementById('j-location').value),
            deadline: PP.blankToNull(document.getElementById('j-deadline').value),
            openings: num('j-openings'),
            minCgpa: num('j-minCgpa'),
            minTenthPercentage: num('j-minTenth'),
            minTwelfthPercentage: num('j-minTwelfth'),
            maxActiveBacklogs: num('j-maxBacklogs'),
            graduationYear: num('j-gradYear'),
            eligibleDepartments: PP.blankToNull(document.getElementById('j-depts').value),
            requiredSkills: PP.blankToNull(document.getElementById('j-skills').value),
            description: PP.blankToNull(document.getElementById('j-description').value)
        };
        try {
            await PP.request(id ? `/api/admin/jobs/${id}` : '/api/admin/jobs', {
                method: id ? 'PUT' : 'POST', body: JSON.stringify(body)
            });
            jobModal.hide();
            PP.showToast(`Job ${id ? 'updated' : 'posted'}!`, 'success');
            loadJobs();
        } catch (err) { PP.showToast(err.message, 'error'); }
    });

    // Applications
    async function populateAppFilters() {
        try {
            const [companies, jobs] = await Promise.all([
                PP.request('/api/admin/companies'),
                PP.request('/api/admin/jobs')
            ]);
            const cSel = document.getElementById('app-company-filter');
            const prevC = cSel.value;
            cSel.innerHTML = '<option value="">All Companies</option>' +
                companies.map(c => `<option value="${c.id}">${PP.escapeHtml(c.name)}</option>`).join('');
            cSel.value = prevC;

            const jSel = document.getElementById('app-job-filter');
            const prevJ = jSel.value;
            jSel.innerHTML = '<option value="">All Jobs</option>' +
                jobs.map(j => `<option value="${j.id}">${PP.escapeHtml(j.title)} (${PP.escapeHtml(j.companyName)})</option>`).join('');
            jSel.value = prevJ;
        } catch { /* ignore */ }
    }

    async function loadApplications() {
        const params = new URLSearchParams();
        const search = document.getElementById('app-search').value.trim();
        const companyId = document.getElementById('app-company-filter').value;
        const jobId = document.getElementById('app-job-filter').value;
        const status = document.getElementById('ad-app-status-filter').value;
        if (search) params.set('search', search);
        if (companyId) params.set('companyId', companyId);
        if (jobId) params.set('jobId', jobId);
        if (status) params.set('status', status);

        try {
            const list = await PP.request(`/api/admin/applications?${params.toString()}`);
            const tbody = document.getElementById('ad-apps-tbody');
            if (!list.length) {
                tbody.innerHTML = '<tr><td colspan="7" class="text-center text-muted py-4">No applications found.</td></tr>';
                return;
            }
            tbody.innerHTML = list.map(a => `
                <tr>
                    <th>${PP.escapeHtml(a.studentName)}<div class="small fw-normal text-muted">${PP.escapeHtml(a.registerNumber)}</div></th>
                    <td data-label="Dept / CGPA">${PP.escapeHtml(a.department || '—')} / ${a.studentCgpa ?? '—'}</td>
                    <td data-label="Job Role">${PP.escapeHtml(a.jobTitle)}</td>
                    <td data-label="Company">${PP.escapeHtml(a.companyName)}</td>
                    <td data-label="Applied On">${PP.formatDate(a.appliedAt)}</td>
                    <td data-label="Status">${PP.statusBadge(a.status)}</td>
                    <td data-label="Actions">
                        <div class="d-flex gap-1 justify-content-end">
                            ${a.hasResume ? `<button class="btn btn-sm btn-outline-secondary a-res-btn" data-stu="${a.studentId}" data-name="${PP.escapeHtml(a.resumeSnapshotName || 'resume.pdf')}" title="Download Resume"><i class="bi bi-download"></i></button>` : ''}
                            <button class="btn btn-sm btn-primary a-upd-btn"
                                data-id="${a.id}"
                                data-status="${a.status}"
                                data-remarks="${PP.escapeHtml(a.adminRemarks || '')}"
                                data-summary="${PP.escapeHtml(a.studentName + ' — ' + a.jobTitle + ' at ' + a.companyName)}">
                                Update
                            </button>
                        </div>
                    </td>
                </tr>
            `).join('');

            tbody.querySelectorAll('.a-res-btn').forEach(btn => btn.addEventListener('click', () => {
                PP.downloadFile(`/api/admin/students/${btn.dataset.stu}/resume/download`, btn.dataset.name)
                    .catch(err => PP.showToast(err.message, 'error'));
            }));

            tbody.querySelectorAll('.a-upd-btn').forEach(btn => btn.addEventListener('click', () => {
                document.getElementById('as-id').value = btn.dataset.id;
                document.getElementById('as-summary').textContent = btn.dataset.summary;
                document.getElementById('as-status').value = btn.dataset.status === 'WITHDRAWN' ? 'REJECTED' : btn.dataset.status;
                document.getElementById('as-remarks').value = btn.dataset.remarks || '';
                appStatusModal.show();
            }));
        } catch (err) { PP.showToast(err.message, 'error'); }
    }

    document.getElementById('app-filter-btn').addEventListener('click', loadApplications);
    document.getElementById('app-export-btn').addEventListener('click', () => {
        const params = new URLSearchParams();
        const search = document.getElementById('app-search').value.trim();
        const companyId = document.getElementById('app-company-filter').value;
        const jobId = document.getElementById('app-job-filter').value;
        const status = document.getElementById('ad-app-status-filter').value;
        if (search) params.set('search', search);
        if (companyId) params.set('companyId', companyId);
        if (jobId) params.set('jobId', jobId);
        if (status) params.set('status', status);
        PP.downloadFile(`/api/admin/applications/export?${params.toString()}`, 'applications.csv')
            .catch(err => PP.showToast(err.message, 'error'));
    });
    document.getElementById('app-status-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const id = document.getElementById('as-id').value;
        try {
            await PP.request(`/api/admin/applications/${id}/status`, {
                method: 'PATCH',
                body: JSON.stringify({
                    status: document.getElementById('as-status').value,
                    adminRemarks: PP.blankToNull(document.getElementById('as-remarks').value)
                })
            });
            appStatusModal.hide();
            PP.showToast('Application status updated & student notified!', 'success');
            loadApplications();
            loadOverview();
        } catch (err) { PP.showToast(err.message, 'error'); }
    });

    // Announcements
    document.getElementById('n-recipient-type').addEventListener('change', (e) => {
        document.getElementById('n-student-id-wrap').classList.toggle('d-none', e.target.value !== 'STUDENT');
    });

    document.getElementById('notif-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const recipientType = document.getElementById('n-recipient-type').value;
        const recipientId = recipientType === 'STUDENT'
            ? Number(document.getElementById('n-recipient-id').value)
            : null;
        try {
            await PP.request('/api/admin/notifications', {
                method: 'POST',
                body: JSON.stringify({
                    recipientType,
                    recipientId,
                    type: document.getElementById('n-type').value,
                    title: document.getElementById('n-title').value.trim(),
                    message: document.getElementById('n-message').value.trim()
                })
            });
            document.getElementById('notif-form').reset();
            document.getElementById('n-student-id-wrap').classList.add('d-none');
            PP.showToast('Notification sent!', 'success');
            loadNotifications();
        } catch (err) { PP.showToast(err.message, 'error'); }
    });

    async function loadNotifications() {
        const list = document.getElementById('ad-notifs-list');
        try {
            const items = await PP.request('/api/admin/notifications');
            if (!items.length) {
                list.innerHTML = '<div class="pp-empty"><i class="bi bi-bell-slash"></i><div class="small">No notifications sent yet.</div></div>';
                return;
            }
            list.innerHTML = items.map(n => `
                <div class="pp-notif-item">
                    <div>
                        <div class="d-flex flex-wrap align-items-center gap-2 mb-1">
                            <span class="pp-badge pp-badge-info">${PP.escapeHtml(n.type)}</span>
                            <span class="pp-badge pp-badge-neutral">${PP.escapeHtml(n.recipientType)}${n.recipientId ? ' #' + n.recipientId : ''}</span>
                            <span class="small text-muted">${PP.formatDateTime(n.createdAt)}</span>
                        </div>
                        <div class="fw-bold small">${PP.escapeHtml(n.title)}</div>
                        <div class="small text-secondary">${PP.escapeHtml(n.message)}</div>
                    </div>
                </div>
            `).join('');
        } catch (err) { PP.showToast(err.message, 'error'); }
    }

    // Admin Change Password
    document.getElementById('admin-password-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const currentPassword = document.getElementById('ap-current').value;
        const newPassword = document.getElementById('ap-new').value;
        const confirmNewPassword = document.getElementById('ap-confirm').value;
        if (!currentPassword || newPassword.length < 8) {
            PP.showToast('Enter your current password and a new password (min 8 chars).', 'error');
            return;
        }
        if (newPassword !== confirmNewPassword) {
            PP.showToast('New password and confirm password do not match.', 'error');
            return;
        }
        const btn = document.getElementById('admin-pw-btn');
        btn.disabled = true;
        try {
            const res = await PP.request('/api/admin/change-password', {
                method: 'POST',
                body: JSON.stringify({ currentPassword, newPassword, confirmNewPassword })
            });
            document.getElementById('admin-password-form').reset();
            PP.showToast(res.message || 'Admin password updated successfully!', 'success');
        } catch (err) {
            PP.showToast(err.message, 'error');
        } finally {
            btn.disabled = false;
        }
    });

    // Initial load
    loadOverview();
})();
