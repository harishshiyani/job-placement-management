/**
 * TalentHub - Job & Placement Management Portal
 * Frontend Application Controller
 */

// Global Fetch Interceptor to automatically attach Admin Token
const originalFetch = window.fetch;
window.fetch = function(url, options) {
    options = options || {};
    options.headers = options.headers || {};
    
    const token = localStorage.getItem('adminToken');
    if (token) {
        if (options.headers instanceof Headers) {
            options.headers.set('Authorization', `Bearer ${token}`);
        } else {
            options.headers['Authorization'] = `Bearer ${token}`;
        }
    }
    return originalFetch(url, options);
};

class PlacementApp {
    constructor() {
        this.apiBase = '/api';
        this.currentView = 'dashboard';
        
        // Data State
        this.companies = [];
        this.jobs = [];
        this.students = [];
        this.applications = [];
        this.stats = null;

        // Chart instances
        this.deptChart = null;
        this.funnelChart = null;

        window.app = this;
        this.init();
    }

    async init() {
        this.bindEvents();
        
        const token = localStorage.getItem('adminToken');
        if (token) {
            // Update admin display name in sidebar footer if present
            const adminUser = JSON.parse(localStorage.getItem('adminUser') || '{}');
            const displayNameEl = document.getElementById('admin-display-name');
            if (displayNameEl && adminUser.fullName) {
                displayNameEl.textContent = adminUser.fullName;
            }

            document.getElementById('login-container')?.classList.add('d-none');
            document.getElementById('app-layout')?.classList.remove('d-none');
            await this.loadInitialData();
        } else {
            document.getElementById('app-layout')?.classList.add('d-none');
            document.getElementById('login-container')?.classList.remove('d-none');
        }
    }

    bindEvents() {
        // Navigation View Switching
        document.querySelectorAll('.sidebar-link[data-view]').forEach(link => {
            link.addEventListener('click', (e) => {
                e.preventDefault();
                const view = link.getAttribute('data-view');
                this.switchView(view);
            });
        });

        // Mobile Sidebar Toggle
        const toggleBtn = document.getElementById('btn-toggle-sidebar');
        if (toggleBtn) {
            toggleBtn.addEventListener('click', () => {
                document.getElementById('main-sidebar').classList.toggle('mobile-open');
            });
        }

        // Global Search Input
        const globalSearch = document.getElementById('global-search-input');
        if (globalSearch) {
            globalSearch.addEventListener('input', (e) => {
                const query = e.target.value.toLowerCase().trim();
                if (this.currentView === 'jobs') {
                    document.getElementById('jobs-filter-search').value = query;
                    this.filterJobs();
                } else if (this.currentView === 'students') {
                    document.getElementById('students-filter-search').value = query;
                    this.filterStudents();
                }
            });
        }

        // Reseed Demo Data Button
        const resetBtn = document.getElementById('btn-reset-demo');
        if (resetBtn) {
            resetBtn.addEventListener('click', () => this.resetDemoData());
        }

        // Jobs Filters
        ['jobs-filter-search', 'jobs-filter-status', 'jobs-filter-type', 'jobs-filter-cgpa'].forEach(id => {
            const el = document.getElementById(id);
            if (el) el.addEventListener('input', () => this.filterJobs());
        });

        // Jobs View Mode Toggle (Grid / Table)
        const btnJobsGrid = document.getElementById('btn-view-jobs-grid');
        const btnJobsTable = document.getElementById('btn-view-jobs-table');
        if (btnJobsGrid && btnJobsTable) {
            btnJobsGrid.addEventListener('click', () => {
                document.getElementById('jobs-grid-container').classList.remove('d-none');
                document.getElementById('jobs-table-container').classList.add('d-none');
                btnJobsGrid.classList.add('active', 'btn-primary');
                btnJobsGrid.classList.remove('btn-outline-secondary');
                btnJobsTable.classList.remove('active', 'btn-primary');
                btnJobsTable.classList.add('btn-outline-secondary');
            });
            btnJobsTable.addEventListener('click', () => {
                document.getElementById('jobs-grid-container').classList.add('d-none');
                document.getElementById('jobs-table-container').classList.remove('d-none');
                btnJobsTable.classList.add('active', 'btn-primary');
                btnJobsTable.classList.remove('btn-outline-secondary');
                btnJobsGrid.classList.remove('active', 'btn-primary');
                btnJobsGrid.classList.add('btn-outline-secondary');
            });
        }

        // Students Filters
        ['students-filter-search', 'students-filter-dept', 'students-filter-status', 'students-filter-cgpa'].forEach(id => {
            const el = document.getElementById(id);
            if (el) el.addEventListener('input', () => this.filterStudents());
        });

        // Applications Filters & View Mode
        const appJobFilter = document.getElementById('apps-filter-job');
        const appStatusFilter = document.getElementById('apps-filter-status');
        if (appJobFilter) appJobFilter.addEventListener('change', () => this.filterApplications());
        if (appStatusFilter) appStatusFilter.addEventListener('change', () => this.filterApplications());

        const btnBoardView = document.getElementById('btn-pipeline-board-view');
        const btnTableView = document.getElementById('btn-pipeline-table-view');
        if (btnBoardView && btnTableView) {
            btnBoardView.addEventListener('click', () => {
                document.getElementById('pipeline-board-container').classList.remove('d-none');
                document.getElementById('pipeline-table-container').classList.add('d-none');
                btnBoardView.classList.add('active', 'btn-outline-primary');
                btnTableView.classList.remove('active', 'btn-outline-primary');
            });
            btnTableView.addEventListener('click', () => {
                document.getElementById('pipeline-board-container').classList.add('d-none');
                document.getElementById('pipeline-table-container').classList.remove('d-none');
                btnTableView.classList.add('active', 'btn-outline-primary');
                btnBoardView.classList.remove('active', 'btn-outline-primary');
            });
        }

        // Logout Button
        const logoutBtn = document.getElementById('btn-logout');
        if (logoutBtn) {
            logoutBtn.addEventListener('click', () => this.handleLogout());
        }
    }

    switchView(viewName) {
        this.currentView = viewName;
        document.querySelectorAll('.sidebar-link').forEach(link => {
            link.classList.toggle('active', link.getAttribute('data-view') === viewName);
        });
        document.querySelectorAll('.view-section').forEach(sec => {
            sec.classList.remove('active-view');
        });
        const activeSec = document.getElementById(`view-${viewName}`);
        if (activeSec) activeSec.classList.add('active-view');

        // Close mobile sidebar if open
        document.getElementById('main-sidebar').classList.remove('mobile-open');

        // Load or refresh specific view data
        if (viewName === 'dashboard') this.loadDashboard();
        if (viewName === 'jobs') this.loadJobs();
        if (viewName === 'students') this.loadStudents();
        if (viewName === 'applications') this.loadApplications();
        if (viewName === 'companies') this.loadCompanies();
        if (viewName === 'analytics') this.loadAnalytics();
    }

    async loadInitialData() {
        await Promise.all([
            this.loadCompanies(),
            this.loadJobs(),
            this.loadStudents(),
            this.loadApplications(),
            this.loadDashboard()
        ]);
    }

    // ================= DASHBOARD & CHARTS =================
    async loadDashboard() {
        try {
            const res = await fetch(`${this.apiBase}/dashboard/stats`);
            const json = await res.json();
            if (json.success && json.data) {
                this.stats = json.data;
                this.renderDashboardKPIs(this.stats);
                this.renderDashboardCharts(this.stats);
                this.renderDashboardFeeds(this.stats);
                this.updateSidebarBadges(this.stats);
            }
        } catch (err) {
            console.error('Error loading dashboard stats:', err);
            this.showToast('Failed to load dashboard metrics', 'error');
        }
    }

    renderDashboardKPIs(stats) {
        document.getElementById('kpi-total-students').textContent = stats.totalStudents || 0;
        document.getElementById('kpi-placed-count').textContent = `${stats.placedStudents || 0} Placed`;
        document.getElementById('kpi-seeking-count').textContent = `${stats.unplacedStudents || 0} Seeking`;
        document.getElementById('kpi-placement-rate').textContent = `${stats.placementRate || 0}%`;
        document.getElementById('kpi-active-drives').textContent = stats.activeDrives || 0;
        document.getElementById('kpi-total-jobs').textContent = `${stats.totalJobs || 0} Drives`;
        document.getElementById('kpi-total-companies').textContent = `${stats.totalCompanies || 0} Partners`;
        document.getElementById('kpi-avg-package').textContent = `₹${stats.averagePackage || 0} LPA`;
        document.getElementById('kpi-max-package').textContent = `Highest: ₹${stats.highestPackage || 0} LPA`;
    }

    updateSidebarBadges(stats) {
        document.getElementById('badge-active-jobs').textContent = stats.activeDrives || 0;
        document.getElementById('badge-total-students').textContent = stats.totalStudents || 0;
        document.getElementById('badge-total-apps').textContent = stats.totalApplications || 0;
        document.getElementById('badge-total-companies').textContent = stats.totalCompanies || 0;
    }

    renderDashboardCharts(stats) {
        // 1. Department Placements Bar Chart
        const deptCtx = document.getElementById('chart-department-placements');
        if (deptCtx && stats.departmentStats) {
            const labels = stats.departmentStats.map(d => d.department);
            const placedData = stats.departmentStats.map(d => d.placed);
            const totalData = stats.departmentStats.map(d => d.total);

            if (this.deptChart) this.deptChart.destroy();

            this.deptChart = new Chart(deptCtx, {
                type: 'bar',
                data: {
                    labels: labels,
                    datasets: [
                        {
                            label: 'Placed Students',
                            data: placedData,
                            backgroundColor: '#4f46e5',
                            borderRadius: 6
                        },
                        {
                            label: 'Total Registered',
                            data: totalData,
                            backgroundColor: '#cbd5e1',
                            borderRadius: 6
                        }
                    ]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: {
                        legend: { position: 'top', labels: { font: { family: 'Plus Jakarta Sans', weight: '600' } } }
                    },
                    scales: {
                        y: { beginAtZero: true, grid: { color: '#f1f5f9' } },
                        x: { grid: { display: false } }
                    }
                }
            });
        }

        // 2. Pipeline Funnel Doughnut Chart
        const funnelCtx = document.getElementById('chart-pipeline-funnel');
        if (funnelCtx && stats.applicationPipeline) {
            const p = stats.applicationPipeline;
            const labels = ['Applied', 'Shortlisted', 'Assessment', 'Tech Interview', 'HR Round', 'Selected (Placed)', 'Rejected'];
            const data = [
                p.APPLIED || 0,
                p.SHORTLISTED || 0,
                p.ONLINE_ASSESSMENT || 0,
                p.TECHNICAL_INTERVIEW || 0,
                p.HR_INTERVIEW || 0,
                p.SELECTED || 0,
                p.REJECTED || 0
            ];

            if (this.funnelChart) this.funnelChart.destroy();

            this.funnelChart = new Chart(funnelCtx, {
                type: 'doughnut',
                data: {
                    labels: labels,
                    datasets: [{
                        data: data,
                        backgroundColor: [
                            '#64748b',
                            '#0ea5e9',
                            '#6366f1',
                            '#f59e0b',
                            '#8b5cf6',
                            '#10b981',
                            '#ef4444'
                        ],
                        borderWidth: 2,
                        borderColor: '#ffffff'
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: {
                        legend: { position: 'bottom', labels: { boxWidth: 12, font: { family: 'Plus Jakarta Sans', size: 11 } } }
                    },
                    cutout: '65%'
                }
            });
        }
    }

    renderDashboardFeeds(stats) {
        // Upcoming Drives
        const drivesContainer = document.getElementById('dashboard-upcoming-drives');
        if (drivesContainer) {
            if (!stats.upcomingDrives || stats.upcomingDrives.length === 0) {
                drivesContainer.innerHTML = `<div class="text-muted p-3 text-center">No active drives right now.</div>`;
            } else {
                drivesContainer.innerHTML = stats.upcomingDrives.map(drive => `
                    <div class="list-group-item py-3 px-0 border-bottom d-flex align-items-center justify-content-between">
                        <div class="d-flex align-items-center gap-3">
                            <div class="company-logo-badge" style="width: 44px; height: 44px;">
                                <img src="${drive.company ? drive.company.logoUrl || 'https://via.placeholder.com/40' : ''}" alt="${drive.company ? drive.company.name : ''}">
                            </div>
                            <div>
                                <h6 class="mb-0 fw-bold">${drive.title}</h6>
                                <div class="text-muted small">${drive.company ? drive.company.name : ''} • <span class="text-primary fw-bold">${drive.ctcFormatted || '₹' + drive.ctcPackage + ' LPA'}</span></div>
                            </div>
                        </div>
                        <div class="text-end">
                            <span class="badge-status open mb-1">Drive Date: ${drive.driveDate || 'TBD'}</span>
                            <div><button class="btn btn-sm btn-link p-0 text-decoration-none fw-bold" onclick="app.showJobDetails(${drive.id})">Details &rarr;</button></div>
                        </div>
                    </div>
                `).join('');
            }
        }

        // Recent Placed Students Wall
        const placedContainer = document.getElementById('dashboard-placed-wall');
        if (placedContainer) {
            if (!stats.recentPlacedStudents || stats.recentPlacedStudents.length === 0) {
                placedContainer.innerHTML = `<div class="text-muted p-3 text-center">No placed students recorded yet.</div>`;
            } else {
                placedContainer.innerHTML = stats.recentPlacedStudents.map(student => `
                    <div class="list-group-item py-3 px-0 border-bottom d-flex align-items-center justify-content-between">
                        <div class="d-flex align-items-center gap-3">
                            <img src="${student.avatarUrl || 'https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100'}" class="student-avatar" alt="${student.fullName}">
                            <div>
                                <h6 class="mb-0 fw-bold">${student.fullName}</h6>
                                <div class="text-muted small">${student.department} (${student.rollNumber}) • <span class="text-dark fw-bold">${student.placedCompany || 'Placed'}</span></div>
                            </div>
                        </div>
                        <div class="text-end">
                            <span class="badge bg-success-subtle text-success border border-success-subtle fw-bold px-3 py-1 rounded-pill">
                                ₹${student.placedPackage || 0} LPA
                            </span>
                        </div>
                    </div>
                `).join('');
            }
        }
    }

    // ================= JOBS MANAGEMENT =================
    async loadJobs() {
        try {
            const res = await fetch(`${this.apiBase}/jobs`);
            const json = await res.json();
            if (json.success) {
                this.jobs = json.data;
                this.filterJobs();
                this.populateJobSelects();
            }
        } catch (err) {
            console.error('Error loading jobs:', err);
            this.showToast('Failed to load campus jobs', 'error');
        }
    }

    filterJobs() {
        const search = (document.getElementById('jobs-filter-search')?.value || '').toLowerCase().trim();
        const status = document.getElementById('jobs-filter-status')?.value || '';
        const type = document.getElementById('jobs-filter-type')?.value || '';
        const minCgpa = parseFloat(document.getElementById('jobs-filter-cgpa')?.value || '0');

        const filtered = this.jobs.filter(job => {
            const matchesSearch = !search || 
                (job.title && job.title.toLowerCase().includes(search)) ||
                (job.company && job.company.name.toLowerCase().includes(search)) ||
                (job.skillsRequired && job.skillsRequired.toLowerCase().includes(search));
            const matchesStatus = !status || (job.status && job.status.toUpperCase() === status.toUpperCase());
            const matchesType = !type || (job.jobType && job.jobType.toLowerCase() === type.toLowerCase());
            const matchesCgpa = !minCgpa || (job.minCgpa && job.minCgpa <= minCgpa);
            return matchesSearch && matchesStatus && matchesType && matchesCgpa;
        });

        this.renderJobsGrid(filtered);
        this.renderJobsTable(filtered);
    }

    renderJobsGrid(jobs) {
        const container = document.getElementById('jobs-grid-container');
        if (!container) return;

        if (jobs.length === 0) {
            container.innerHTML = `
                <div class="col-12 text-center py-5">
                    <i class="fa-solid fa-briefcase fa-3x text-muted mb-3"></i>
                    <h5 class="text-muted">No campus job drives found matching criteria.</h5>
                </div>
            `;
            return;
        }

        container.innerHTML = jobs.map(job => {
            const skillsArr = job.skillsRequired ? job.skillsRequired.split(',').map(s => s.trim()) : [];
            const statusClass = job.status === 'OPEN' ? 'open' : (job.status === 'CLOSED' ? 'closed' : 'upcoming');
            
            return `
                <div class="job-card">
                    <div>
                        <div class="d-flex justify-content-between align-items-start mb-2">
                            <span class="badge-status ${statusClass}">${job.status}</span>
                            <div class="dropdown">
                                <button class="btn btn-sm btn-light rounded-circle" data-bs-toggle="dropdown">
                                    <i class="fa-solid fa-ellipsis-vertical"></i>
                                </button>
                                <ul class="dropdown-menu dropdown-menu-end shadow-sm">
                                    <li><a class="dropdown-item" href="#" onclick="app.editJob(${job.id})"><i class="fa-solid fa-pen text-primary me-2"></i> Edit Drive</a></li>
                                    <li><a class="dropdown-item text-danger" href="#" onclick="app.deleteJob(${job.id})"><i class="fa-solid fa-trash me-2"></i> Delete</a></li>
                                </ul>
                            </div>
                        </div>

                        <div class="job-card-header">
                            <div class="company-logo-badge">
                                <img src="${job.company ? job.company.logoUrl || 'https://via.placeholder.com/50' : ''}" alt="${job.company ? job.company.name : ''}">
                            </div>
                            <div>
                                <h5 class="job-title">${job.title}</h5>
                                <div class="company-name">${job.company ? job.company.name : 'Unknown'}</div>
                            </div>
                        </div>

                        <div class="job-ctc-pill">
                            <i class="fa-solid fa-sack-dollar me-1"></i> ${job.ctcFormatted || '₹' + job.ctcPackage + ' LPA'}
                        </div>

                        <div class="job-meta-grid">
                            <div class="job-meta-item">
                                <i class="fa-solid fa-graduation-cap"></i> Min CGPA: <strong>${job.minCgpa || '6.0'}</strong>
                            </div>
                            <div class="job-meta-item">
                                <i class="fa-solid fa-users"></i> Vacancies: <strong>${job.vacancies || 10}</strong>
                            </div>
                            <div class="job-meta-item">
                                <i class="fa-solid fa-location-dot"></i> <span>${job.location || 'Pan India'}</span>
                            </div>
                            <div class="job-meta-item">
                                <i class="fa-solid fa-calendar"></i> Drive: <strong>${job.driveDate || 'TBD'}</strong>
                            </div>
                        </div>

                        <div class="mb-3">
                            <div class="text-muted small fw-bold mb-1">Eligible Branches:</div>
                            <span class="badge bg-light text-dark border me-1">${job.eligibleBranches || 'All Branches'}</span>
                        </div>

                        <div class="mb-2">
                            ${skillsArr.slice(0, 4).map(s => `<span class="skill-tag">${s}</span>`).join('')}
                            ${skillsArr.length > 4 ? `<span class="skill-tag">+${skillsArr.length - 4} more</span>` : ''}
                        </div>
                    </div>

                    <div class="job-card-actions">
                        <button class="btn btn-sm btn-outline-secondary" onclick="app.showJobDetails(${job.id})">
                            <i class="fa-solid fa-circle-info me-1"></i> Overview
                        </button>
                        <button class="btn btn-sm btn-primary-custom" onclick="app.openApplyModalForJob(${job.id})">
                            <i class="fa-solid fa-paper-plane me-1"></i> Apply Student
                        </button>
                    </div>
                </div>
            `;
        }).join('');
    }

    renderJobsTable(jobs) {
        const tbody = document.getElementById('jobs-table-body');
        if (!tbody) return;

        if (jobs.length === 0) {
            tbody.innerHTML = `<tr><td colspan="7" class="text-center py-4 text-muted">No campus job drives found.</td></tr>`;
            return;
        }

        tbody.innerHTML = jobs.map(job => `
            <tr>
                <td>
                    <div class="d-flex align-items-center gap-3">
                        <div class="company-logo-badge" style="width: 38px; height: 38px;">
                            <img src="${job.company ? job.company.logoUrl : ''}" alt="">
                        </div>
                        <div>
                            <div class="fw-bold">${job.title}</div>
                            <div class="text-muted small">${job.company ? job.company.name : ''}</div>
                        </div>
                    </div>
                </td>
                <td><span class="badge bg-light text-dark border">${job.jobType}</span></td>
                <td><span class="fw-bold text-primary">${job.ctcFormatted || '₹' + job.ctcPackage + ' LPA'}</span></td>
                <td><span class="small">Min ${job.minCgpa} CGPA (${job.eligibleBranches})</span></td>
                <td>${job.driveDate || 'TBD'}</td>
                <td><span class="badge-status ${job.status === 'OPEN' ? 'open' : 'closed'}">${job.status}</span></td>
                <td class="text-end">
                    <button class="btn btn-sm btn-light" onclick="app.showJobDetails(${job.id})" title="Details"><i class="fa-solid fa-eye"></i></button>
                    <button class="btn btn-sm btn-light text-primary" onclick="app.editJob(${job.id})" title="Edit"><i class="fa-solid fa-pen"></i></button>
                    <button class="btn btn-sm btn-light text-danger" onclick="app.deleteJob(${job.id})" title="Delete"><i class="fa-solid fa-trash"></i></button>
                </td>
            </tr>
        `).join('');
    }

    resetJobForm() {
        document.getElementById('form-job').reset();
        document.getElementById('job-form-id').value = '';
        document.getElementById('modal-job-title').innerHTML = `<i class="fa-solid fa-briefcase text-primary me-2"></i> Post Campus Job Drive`;
        document.getElementById('btn-save-job').textContent = 'Save Job Drive';
    }

    editJob(id) {
        const job = this.jobs.find(j => j.id === id);
        if (!job) return;

        document.getElementById('job-form-id').value = job.id;
        document.getElementById('job-title').value = job.title;
        document.getElementById('job-company-id').value = job.company ? job.company.id : '';
        document.getElementById('job-type').value = job.jobType || 'Full-Time';
        document.getElementById('job-ctc').value = job.ctcPackage;
        document.getElementById('job-min-cgpa').value = job.minCgpa;
        document.getElementById('job-branches').value = job.eligibleBranches || '';
        document.getElementById('job-location').value = job.location || '';
        document.getElementById('job-vacancies').value = job.vacancies || 10;
        document.getElementById('job-drive-date').value = job.driveDate || '';
        document.getElementById('job-deadline').value = job.applicationDeadline || '';
        document.getElementById('job-status').value = job.status || 'OPEN';
        document.getElementById('job-skills').value = job.skillsRequired || '';
        document.getElementById('job-description').value = job.description || '';

        document.getElementById('modal-job-title').innerHTML = `<i class="fa-solid fa-pen-to-square text-primary me-2"></i> Edit Campus Job Drive`;
        document.getElementById('btn-save-job').textContent = 'Update Job Drive';

        const modal = new bootstrap.Modal(document.getElementById('modal-job'));
        modal.show();
    }

    async handleJobSubmit(e) {
        e.preventDefault();
        const id = document.getElementById('job-form-id').value;
        const companyId = document.getElementById('job-company-id').value;

        const payload = {
            title: document.getElementById('job-title').value,
            jobType: document.getElementById('job-type').value,
            ctcPackage: parseFloat(document.getElementById('job-ctc').value),
            minCgpa: parseFloat(document.getElementById('job-min-cgpa').value),
            eligibleBranches: document.getElementById('job-branches').value,
            location: document.getElementById('job-location').value,
            vacancies: parseInt(document.getElementById('job-vacancies').value),
            driveDate: document.getElementById('job-drive-date').value || null,
            applicationDeadline: document.getElementById('job-deadline').value || null,
            status: document.getElementById('job-status').value,
            skillsRequired: document.getElementById('job-skills').value,
            description: document.getElementById('job-description').value
        };

        try {
            const url = id ? `${this.apiBase}/jobs/${id}?companyId=${companyId}` : `${this.apiBase}/jobs?companyId=${companyId}`;
            const method = id ? 'PUT' : 'POST';

            const res = await fetch(url, {
                method: method,
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });

            const json = await res.json();
            if (json.success) {
                this.showToast(id ? 'Job drive updated successfully' : 'New job drive posted successfully', 'success');
                bootstrap.Modal.getInstance(document.getElementById('modal-job'))?.hide();
                await this.loadJobs();
                await this.loadDashboard();
            } else {
                this.showToast(json.message || 'Error saving job', 'error');
            }
        } catch (err) {
            console.error('Error submitting job:', err);
            this.showToast('Network error while saving job', 'error');
        }
    }

    async deleteJob(id) {
        if (!confirm('Are you sure you want to delete this campus job drive? All associated applications will also be removed.')) return;

        try {
            const res = await fetch(`${this.apiBase}/jobs/${id}`, { method: 'DELETE' });
            const json = await res.json();
            if (json.success) {
                this.showToast('Job drive deleted', 'info');
                await this.loadJobs();
                await this.loadApplications();
                await this.loadDashboard();
            }
        } catch (err) {
            console.error('Error deleting job:', err);
            this.showToast('Failed to delete job', 'error');
        }
    }

    showJobDetails(id) {
        const job = this.jobs.find(j => j.id === id);
        if (!job) return;

        document.getElementById('job-details-title').textContent = `${job.title} — ${job.company ? job.company.name : ''}`;
        
        const body = document.getElementById('job-details-body');
        body.innerHTML = `
            <div class="d-flex align-items-center gap-3 p-3 bg-light rounded-3 mb-3">
                <div class="company-logo-badge" style="width: 56px; height: 56px;">
                    <img src="${job.company ? job.company.logoUrl : ''}" alt="">
                </div>
                <div>
                    <h5 class="fw-bold mb-0">${job.title}</h5>
                    <div class="text-muted">${job.company ? job.company.name : ''} • ${job.company ? job.company.location : ''}</div>
                </div>
                <div class="ms-auto text-end">
                    <div class="job-ctc-pill mb-0">${job.ctcFormatted || '₹' + job.ctcPackage + ' LPA'}</div>
                </div>
            </div>

            <div class="row g-3 mb-3">
                <div class="col-md-4">
                    <div class="p-2 border rounded">
                        <div class="text-muted small">Job Type</div>
                        <div class="fw-bold">${job.jobType}</div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="p-2 border rounded">
                        <div class="text-muted small">Minimum CGPA</div>
                        <div class="fw-bold">${job.minCgpa} / 10.0</div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="p-2 border rounded">
                        <div class="text-muted small">Eligible Branches</div>
                        <div class="fw-bold">${job.eligibleBranches}</div>
                    </div>
                </div>
            </div>

            <div class="mb-3">
                <h6 class="fw-bold">Description & Overview</h6>
                <p class="text-muted">${job.description || 'No description provided.'}</p>
            </div>

            <div class="mb-3">
                <h6 class="fw-bold">Key Skills Required</h6>
                <div>${(job.skillsRequired || '').split(',').map(s => `<span class="skill-tag">${s.trim()}</span>`).join('')}</div>
            </div>

            <div class="p-3 bg-light rounded border">
                <div class="row">
                    <div class="col-6"><strong>Drive Date:</strong> ${job.driveDate || 'TBD'}</div>
                    <div class="col-6"><strong>Deadline:</strong> ${job.applicationDeadline || 'TBD'}</div>
                </div>
            </div>
        `;

        document.getElementById('btn-quick-apply-trigger').onclick = () => {
            bootstrap.Modal.getInstance(document.getElementById('modal-job-details'))?.hide();
            this.openApplyModalForJob(job.id);
        };

        const modal = new bootstrap.Modal(document.getElementById('modal-job-details'));
        modal.show();
    }

    openApplyModalForJob(jobId) {
        document.getElementById('apply-job-id').value = jobId;
        const modal = new bootstrap.Modal(document.getElementById('modal-new-application'));
        modal.show();
    }

    // ================= STUDENTS MANAGEMENT =================
    async loadStudents() {
        try {
            const res = await fetch(`${this.apiBase}/students`);
            const json = await res.json();
            if (json.success) {
                this.students = json.data;
                this.filterStudents();
                this.populateStudentSelects();
            }
        } catch (err) {
            console.error('Error loading students:', err);
            this.showToast('Failed to load students directory', 'error');
        }
    }

    filterStudents() {
        const search = (document.getElementById('students-filter-search')?.value || '').toLowerCase().trim();
        const dept = document.getElementById('students-filter-dept')?.value || '';
        const status = document.getElementById('students-filter-status')?.value || '';
        const minCgpa = parseFloat(document.getElementById('students-filter-cgpa')?.value || '0');

        const filtered = this.students.filter(s => {
            const matchesSearch = !search ||
                (s.fullName && s.fullName.toLowerCase().includes(search)) ||
                (s.rollNumber && s.rollNumber.toLowerCase().includes(search)) ||
                (s.skills && s.skills.toLowerCase().includes(search));
            const matchesDept = !dept || (s.department && s.department.toUpperCase() === dept.toUpperCase());
            const matchesStatus = !status || (s.placementStatus && s.placementStatus.toUpperCase() === status.toUpperCase());
            const matchesCgpa = !minCgpa || (s.cgpa && s.cgpa >= minCgpa);
            return matchesSearch && matchesDept && matchesStatus && matchesCgpa;
        });

        document.getElementById('students-filtered-count').textContent = filtered.length;
        this.renderStudentsTable(filtered);
    }

    renderStudentsTable(students) {
        const tbody = document.getElementById('students-table-body');
        if (!tbody) return;

        if (students.length === 0) {
            tbody.innerHTML = `<tr><td colspan="7" class="text-center py-4 text-muted">No student profiles found matching filters.</td></tr>`;
            return;
        }

        tbody.innerHTML = students.map(s => {
            const skillsArr = s.skills ? s.skills.split(',').map(x => x.trim()) : [];
            const cgpaClass = s.cgpa >= 8.5 ? 'cgpa-high' : (s.cgpa >= 7.0 ? 'cgpa-mid' : 'cgpa-low');
            let statusBadge = '';
            if (s.placementStatus === 'PLACED') {
                statusBadge = `<span class="badge-status placed"><i class="fa-solid fa-circle-check"></i> Placed: ${s.placedCompany || ''} (₹${s.placedPackage || 0} LPA)</span>`;
            } else if (s.placementStatus === 'IN_PROCESS') {
                statusBadge = `<span class="badge-status in-process"><i class="fa-solid fa-spinner fa-spin-pulse"></i> In Process</span>`;
            } else {
                statusBadge = `<span class="badge-status unplaced">Seeking Placement</span>`;
            }

            return `
                <tr>
                    <td>
                        <div class="d-flex align-items-center gap-3">
                            <img src="${s.avatarUrl || 'https://via.placeholder.com/40'}" class="student-avatar" alt="${s.fullName}">
                            <div>
                                <div class="fw-bold">${s.fullName}</div>
                                <div class="text-muted small">${s.email}</div>
                            </div>
                        </div>
                    </td>
                    <td><span class="fw-bold font-monospace">${s.rollNumber}</span></td>
                    <td><span class="badge bg-light text-dark border">${s.department} (${s.batchYear})</span></td>
                    <td><span class="student-cgpa-badge ${cgpaClass}">${s.cgpa.toFixed(2)}</span></td>
                    <td>
                        <div style="max-width: 250px;">
                            ${skillsArr.slice(0, 3).map(sk => `<span class="skill-tag">${sk}</span>`).join('')}
                            ${skillsArr.length > 3 ? `<span class="skill-tag">+${skillsArr.length - 3}</span>` : ''}
                        </div>
                    </td>
                    <td>${statusBadge}</td>
                    <td class="text-end">
                        <button class="btn btn-sm btn-light" onclick="app.showStudentProfile(${s.id})" title="View 360 Profile"><i class="fa-solid fa-id-badge text-info"></i></button>
                        <button class="btn btn-sm btn-light text-primary" onclick="app.editStudent(${s.id})" title="Edit"><i class="fa-solid fa-pen"></i></button>
                        <button class="btn btn-sm btn-light text-danger" onclick="app.deleteStudent(${s.id})" title="Delete"><i class="fa-solid fa-trash"></i></button>
                    </td>
                </tr>
            `;
        }).join('');
    }

    resetStudentForm() {
        document.getElementById('form-student').reset();
        document.getElementById('student-form-id').value = '';
        document.getElementById('modal-student-title').innerHTML = `<i class="fa-solid fa-user-graduate text-primary me-2"></i> Register Student Candidate`;
        document.getElementById('btn-save-student').textContent = 'Save Student';
    }

    editStudent(id) {
        const student = this.students.find(s => s.id === id);
        if (!student) return;

        document.getElementById('student-form-id').value = student.id;
        document.getElementById('student-roll').value = student.rollNumber;
        document.getElementById('student-name').value = student.fullName;
        document.getElementById('student-email').value = student.email;
        document.getElementById('student-phone').value = student.phone || '';
        document.getElementById('student-dept').value = student.department;
        document.getElementById('student-batch').value = student.batchYear || 2026;
        document.getElementById('student-cgpa').value = student.cgpa;
        document.getElementById('student-skills').value = student.skills || '';
        document.getElementById('student-linkedin').value = student.linkedinUrl || '';
        document.getElementById('student-github').value = student.githubUrl || '';
        document.getElementById('student-status').value = student.placementStatus || 'UNPLACED';
        document.getElementById('student-avatar').value = student.avatarUrl || '';

        document.getElementById('modal-student-title').innerHTML = `<i class="fa-solid fa-user-pen text-primary me-2"></i> Edit Student Profile`;
        document.getElementById('btn-save-student').textContent = 'Update Student';

        const modal = new bootstrap.Modal(document.getElementById('modal-student'));
        modal.show();
    }

    async handleStudentSubmit(e) {
        e.preventDefault();
        const id = document.getElementById('student-form-id').value;

        const payload = {
            rollNumber: document.getElementById('student-roll').value.trim(),
            fullName: document.getElementById('student-name').value.trim(),
            email: document.getElementById('student-email').value.trim(),
            phone: document.getElementById('student-phone').value.trim(),
            department: document.getElementById('student-dept').value,
            batchYear: parseInt(document.getElementById('student-batch').value),
            cgpa: parseFloat(document.getElementById('student-cgpa').value),
            skills: document.getElementById('student-skills').value.trim(),
            linkedinUrl: document.getElementById('student-linkedin').value.trim(),
            githubUrl: document.getElementById('student-github').value.trim(),
            placementStatus: document.getElementById('student-status').value,
            avatarUrl: document.getElementById('student-avatar').value.trim()
        };

        try {
            const url = id ? `${this.apiBase}/students/${id}` : `${this.apiBase}/students`;
            const method = id ? 'PUT' : 'POST';

            const res = await fetch(url, {
                method: method,
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });

            const json = await res.json();
            if (json.success) {
                this.showToast(id ? 'Student profile updated' : 'New student registered successfully', 'success');
                bootstrap.Modal.getInstance(document.getElementById('modal-student'))?.hide();
                await this.loadStudents();
                await this.loadDashboard();
            } else {
                this.showToast(json.message || 'Error saving student', 'error');
            }
        } catch (err) {
            console.error('Error submitting student:', err);
            this.showToast('Network error while saving student', 'error');
        }
    }

    async deleteStudent(id) {
        if (!confirm('Are you sure you want to remove this student? All their applications will also be deleted.')) return;

        try {
            const res = await fetch(`${this.apiBase}/students/${id}`, { method: 'DELETE' });
            const json = await res.json();
            if (json.success) {
                this.showToast('Student record deleted', 'info');
                await this.loadStudents();
                await this.loadApplications();
                await this.loadDashboard();
            }
        } catch (err) {
            console.error('Error deleting student:', err);
            this.showToast('Failed to delete student', 'error');
        }
    }

    async showStudentProfile(id) {
        const student = this.students.find(s => s.id === id);
        if (!student) return;

        // Fetch applications for this student
        const studentApps = this.applications.filter(a => a.student && a.student.id === id);

        const body = document.getElementById('student-profile-body');
        body.innerHTML = `
            <div class="d-flex align-items-center gap-3 p-3 bg-light rounded-3 mb-4">
                <img src="${student.avatarUrl || 'https://via.placeholder.com/80'}" class="rounded-circle border" style="width: 70px; height: 70px; object-fit: cover;">
                <div>
                    <h4 class="fw-bold mb-1">${student.fullName}</h4>
                    <div class="text-muted small">${student.department} • Roll No: ${student.rollNumber} • Batch of ${student.batchYear}</div>
                    <div class="mt-1">
                        ${student.linkedinUrl ? `<a href="${student.linkedinUrl}" target="_blank" class="badge bg-primary text-white text-decoration-none me-1"><i class="fa-brands fa-linkedin me-1"></i> LinkedIn</a>` : ''}
                        ${student.githubUrl ? `<a href="${student.githubUrl}" target="_blank" class="badge bg-dark text-white text-decoration-none me-1"><i class="fa-brands fa-github me-1"></i> GitHub</a>` : ''}
                    </div>
                </div>
                <div class="ms-auto text-end">
                    <div class="student-cgpa-badge cgpa-high mb-1 fs-6">${student.cgpa.toFixed(2)} CGPA</div>
                    <div class="small fw-bold text-muted">${student.placementStatus}</div>
                </div>
            </div>

            <div class="row g-3 mb-4">
                <div class="col-md-6">
                    <div class="p-3 border rounded">
                        <div class="text-muted small">Email Address</div>
                        <div class="fw-bold">${student.email}</div>
                    </div>
                </div>
                <div class="col-md-6">
                    <div class="p-3 border rounded">
                        <div class="text-muted small">Phone Number</div>
                        <div class="fw-bold">${student.phone || 'Not Provided'}</div>
                    </div>
                </div>
            </div>

            <div class="mb-4">
                <h6 class="fw-bold mb-2">Technical Competencies & Skills</h6>
                <div>${(student.skills || '').split(',').map(sk => `<span class="skill-tag">${sk.trim()}</span>`).join('')}</div>
            </div>

            <h6 class="fw-bold mb-3"><i class="fa-solid fa-timeline me-2 text-primary"></i> Applied Campus Placement Drives (${studentApps.length})</h6>
            <div class="list-group">
                ${studentApps.length === 0 ? `<div class="text-muted text-center py-3">No applications submitted yet.</div>` : studentApps.map(app => `
                    <div class="list-group-item d-flex justify-content-between align-items-center">
                        <div>
                            <div class="fw-bold">${app.jobPosting ? app.jobPosting.title : ''}</div>
                            <div class="text-muted small">${app.jobPosting && app.jobPosting.company ? app.jobPosting.company.name : ''} • Applied: ${app.applyDate}</div>
                            <div class="text-info small mt-1"><i class="fa-solid fa-circle-notch fa-spin me-1"></i> ${app.currentRound || 'In Review'}</div>
                        </div>
                        <div class="text-end">
                            <span class="badge-status ${app.status === 'SELECTED' ? 'placed' : (app.status === 'REJECTED' ? 'closed' : 'in-process')}">${app.status}</span>
                        </div>
                    </div>
                `).join('')}
            </div>
        `;

        const modal = new bootstrap.Modal(document.getElementById('modal-student-profile'));
        modal.show();
    }

    // ================= APPLICATIONS & PIPELINE =================
    async loadApplications() {
        try {
            const res = await fetch(`${this.apiBase}/applications`);
            const json = await res.json();
            if (json.success) {
                this.applications = json.data;
                this.filterApplications();
            }
        } catch (err) {
            console.error('Error loading applications:', err);
            this.showToast('Failed to load applications', 'error');
        }
    }

    filterApplications() {
        const jobId = document.getElementById('apps-filter-job')?.value || '';
        const status = document.getElementById('apps-filter-status')?.value || '';

        const filtered = this.applications.filter(a => {
            const matchesJob = !jobId || (a.jobPosting && a.jobPosting.id.toString() === jobId);
            const matchesStatus = !status || (a.status && a.status.toUpperCase() === status.toUpperCase());
            return matchesJob && matchesStatus;
        });

        this.renderPipelineBoard(filtered);
        this.renderPipelineTable(filtered);
    }

    renderPipelineBoard(applications) {
        const stages = ['APPLIED', 'SHORTLISTED', 'ONLINE_ASSESSMENT', 'TECHNICAL_INTERVIEW', 'HR_INTERVIEW', 'SELECTED', 'REJECTED'];
        
        stages.forEach(stage => {
            const stageApps = applications.filter(a => (a.status || 'APPLIED').toUpperCase() === stage);
            
            const countEl = document.getElementById(`stage-count-${stage}`);
            if (countEl) countEl.textContent = stageApps.length;

            const container = document.getElementById(`stage-cards-${stage}`);
            if (container) {
                if (stageApps.length === 0) {
                    container.innerHTML = `<div class="text-muted small text-center py-3">No candidates</div>`;
                } else {
                    container.innerHTML = stageApps.map(app => `
                        <div class="pipeline-card">
                            <div class="d-flex align-items-center gap-2 mb-2">
                                <img src="${app.student ? app.student.avatarUrl || 'https://via.placeholder.com/32' : ''}" class="rounded-circle" style="width: 28px; height: 28px; object-fit: cover;">
                                <div class="overflow-hidden">
                                    <div class="fw-bold small text-truncate">${app.student ? app.student.fullName : 'Candidate'}</div>
                                    <div class="text-muted" style="font-size: 0.72rem;">${app.student ? app.student.department + ' • ' + app.student.cgpa + ' CGPA' : ''}</div>
                                </div>
                            </div>
                            <div class="p-2 bg-light rounded mb-2" style="font-size: 0.78rem;">
                                <div class="fw-bold text-truncate">${app.jobPosting ? app.jobPosting.title : ''}</div>
                                <div class="text-muted">${app.jobPosting && app.jobPosting.company ? app.jobPosting.company.name : ''}</div>
                            </div>
                            <div class="d-flex justify-content-between align-items-center mt-2">
                                <span class="text-muted" style="font-size: 0.7rem;">${app.currentRound || 'Review'}</span>
                                <button class="btn btn-sm btn-outline-primary py-0 px-2" style="font-size: 0.72rem;" onclick="app.openUpdateStatusModal(${app.id})">
                                    Move &rarr;
                                </button>
                            </div>
                        </div>
                    `).join('');
                }
            }
        });
    }

    renderPipelineTable(applications) {
        const tbody = document.getElementById('applications-table-body');
        if (!tbody) return;

        if (applications.length === 0) {
            tbody.innerHTML = `<tr><td colspan="7" class="text-center py-4 text-muted">No applications found.</td></tr>`;
            return;
        }

        tbody.innerHTML = applications.map(app => `
            <tr>
                <td>
                    <div class="d-flex align-items-center gap-2">
                        <img src="${app.student ? app.student.avatarUrl : ''}" class="rounded-circle" style="width: 32px; height: 32px;">
                        <div>
                            <div class="fw-bold">${app.student ? app.student.fullName : ''}</div>
                            <div class="text-muted small">${app.student ? app.student.rollNumber : ''}</div>
                        </div>
                    </div>
                </td>
                <td>
                    <div class="fw-bold">${app.jobPosting ? app.jobPosting.title : ''}</div>
                    <div class="text-muted small">${app.jobPosting && app.jobPosting.company ? app.jobPosting.company.name : ''}</div>
                </td>
                <td>${app.applyDate}</td>
                <td><span class="badge bg-light text-dark border">${app.currentRound || 'Review'}</span></td>
                <td><span class="badge-status ${app.status === 'SELECTED' ? 'placed' : (app.status === 'REJECTED' ? 'closed' : 'in-process')}">${app.status}</span></td>
                <td class="small text-muted" style="max-width: 200px;">${app.interviewerRemarks || '—'}</td>
                <td class="text-end">
                    <button class="btn btn-sm btn-outline-primary" onclick="app.openUpdateStatusModal(${app.id})">
                        <i class="fa-solid fa-sliders me-1"></i> Update
                    </button>
                    <button class="btn btn-sm btn-light text-danger" onclick="app.deleteApplication(${app.id})">
                        <i class="fa-solid fa-trash"></i>
                    </button>
                </td>
            </tr>
        `).join('');
    }

    openUpdateStatusModal(appId) {
        const app = this.applications.find(a => a.id === appId);
        if (!app) return;

        document.getElementById('status-app-id').value = app.id;
        document.getElementById('status-modal-student-name').textContent = app.student ? `${app.student.fullName} (${app.student.rollNumber})` : '';
        document.getElementById('status-modal-job-name').textContent = app.jobPosting ? `${app.jobPosting.title} at ${app.jobPosting.company.name}` : '';
        document.getElementById('status-select').value = app.status;
        document.getElementById('status-round').value = app.currentRound || '';
        document.getElementById('status-remarks').value = app.interviewerRemarks || '';
        document.getElementById('status-offer-ctc').value = app.offerPackage || (app.jobPosting ? app.jobPosting.ctcPackage : '');

        const modal = new bootstrap.Modal(document.getElementById('modal-update-status'));
        modal.show();
    }

    async handleUpdateStatusSubmit(e) {
        e.preventDefault();
        const id = document.getElementById('status-app-id').value;
        const status = document.getElementById('status-select').value;
        const round = document.getElementById('status-round').value;
        const remarks = document.getElementById('status-remarks').value;
        const offer = document.getElementById('status-offer-ctc').value ? parseFloat(document.getElementById('status-offer-ctc').value) : null;

        try {
            const res = await fetch(`${this.apiBase}/applications/${id}/status`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    status: status,
                    currentRound: round,
                    interviewerRemarks: remarks,
                    offerPackage: offer
                })
            });

            const json = await res.json();
            if (json.success) {
                this.showToast(`Stage updated to ${status}`, 'success');
                bootstrap.Modal.getInstance(document.getElementById('modal-update-status'))?.hide();
                await this.loadApplications();
                await this.loadStudents();
                await this.loadDashboard();
            } else {
                this.showToast(json.message || 'Error updating status', 'error');
            }
        } catch (err) {
            console.error('Error updating status:', err);
            this.showToast('Network error while updating application', 'error');
        }
    }

    async handleApplicationSubmit(e) {
        e.preventDefault();
        const jobId = document.getElementById('apply-job-id').value;
        const studentId = document.getElementById('apply-student-id').value;
        const remarks = document.getElementById('apply-remarks').value;

        try {
            const res = await fetch(`${this.apiBase}/applications`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    jobId: parseInt(jobId),
                    studentId: parseInt(studentId),
                    interviewerRemarks: remarks
                })
            });

            const json = await res.json();
            if (json.success) {
                this.showToast('Candidate applied to campus drive successfully!', 'success');
                bootstrap.Modal.getInstance(document.getElementById('modal-new-application'))?.hide();
                document.getElementById('form-application').reset();
                await this.loadApplications();
                await this.loadStudents();
                await this.loadDashboard();
            } else {
                this.showToast(json.message || 'Application failed', 'error');
            }
        } catch (err) {
            console.error('Error submitting application:', err);
            this.showToast('Network error while submitting application', 'error');
        }
    }

    async deleteApplication(id) {
        if (!confirm('Are you sure you want to remove this application?')) return;

        try {
            const res = await fetch(`${this.apiBase}/applications/${id}`, { method: 'DELETE' });
            const json = await res.json();
            if (json.success) {
                this.showToast('Application deleted', 'info');
                await this.loadApplications();
                await this.loadDashboard();
            }
        } catch (err) {
            console.error('Error deleting application:', err);
            this.showToast('Failed to delete application', 'error');
        }
    }

    // ================= COMPANIES MANAGEMENT =================
    async loadCompanies() {
        try {
            const res = await fetch(`${this.apiBase}/companies`);
            const json = await res.json();
            if (json.success) {
                this.companies = json.data;
                this.renderCompaniesGrid(this.companies);
                this.populateCompanySelects();
            }
        } catch (err) {
            console.error('Error loading companies:', err);
            this.showToast('Failed to load partner companies', 'error');
        }
    }

    renderCompaniesGrid(companies) {
        const container = document.getElementById('companies-grid-container');
        if (!container) return;

        if (companies.length === 0) {
            container.innerHTML = `<div class="col-12 text-center py-5 text-muted">No partnering companies found.</div>`;
            return;
        }

        container.innerHTML = companies.map(c => {
            const jobCount = this.jobs.filter(j => j.company && j.company.id === c.id).length;

            return `
                <div class="col-xl-4 col-md-6">
                    <div class="modern-card h-100 d-flex flex-direction-column justify-content-between">
                        <div>
                            <div class="d-flex justify-content-between align-items-start mb-3">
                                <div class="company-logo-badge" style="width: 60px; height: 60px;">
                                    <img src="${c.logoUrl || 'https://via.placeholder.com/60'}" alt="${c.name}">
                                </div>
                                <span class="badge bg-primary-subtle text-primary fw-bold px-3 py-2 rounded-pill">
                                    ${jobCount} Active Drives
                                </span>
                            </div>

                            <h5 class="fw-bold mb-1">${c.name}</h5>
                            <div class="text-muted small mb-2"><i class="fa-solid fa-tag me-1"></i> ${c.industry || 'Technology'} • ${c.location || 'India'}</div>
                            <p class="text-muted small mb-3">${c.description || 'Global corporate partner participating in campus hiring.'}</p>

                            <div class="p-2 bg-light rounded-3 small mb-3">
                                <div><i class="fa-solid fa-user-tie text-secondary me-2"></i> ${c.contactPerson || 'HR Campus Relations'}</div>
                                ${c.email ? `<div><i class="fa-solid fa-envelope text-secondary me-2"></i> ${c.email}</div>` : ''}
                                ${c.website ? `<div><i class="fa-solid fa-globe text-secondary me-2"></i> <a href="${c.website}" target="_blank" class="text-decoration-none">${c.website}</a></div>` : ''}
                            </div>
                        </div>

                        <div class="d-flex justify-content-end gap-2 pt-3 border-top">
                            <button class="btn btn-sm btn-outline-primary" onclick="app.editCompany(${c.id})"><i class="fa-solid fa-pen me-1"></i> Edit</button>
                            <button class="btn btn-sm btn-outline-danger" onclick="app.deleteCompany(${c.id})"><i class="fa-solid fa-trash me-1"></i> Delete</button>
                        </div>
                    </div>
                </div>
            `;
        }).join('');
    }

    resetCompanyForm() {
        document.getElementById('form-company').reset();
        document.getElementById('company-form-id').value = '';
        document.getElementById('modal-company-title').innerHTML = `<i class="fa-solid fa-building text-primary me-2"></i> Add Partner Company`;
        document.getElementById('btn-save-company').textContent = 'Save Company';
    }

    editCompany(id) {
        const company = this.companies.find(c => c.id === id);
        if (!company) return;

        document.getElementById('company-form-id').value = company.id;
        document.getElementById('company-name').value = company.name;
        document.getElementById('company-industry').value = company.industry || '';
        document.getElementById('company-location').value = company.location || '';
        document.getElementById('company-website').value = company.website || '';
        document.getElementById('company-email').value = company.email || '';
        document.getElementById('company-phone').value = company.phone || '';
        document.getElementById('company-logo').value = company.logoUrl || '';
        document.getElementById('company-contact').value = company.contactPerson || '';
        document.getElementById('company-desc').value = company.description || '';

        document.getElementById('modal-company-title').innerHTML = `<i class="fa-solid fa-pen-to-square text-primary me-2"></i> Edit Company`;
        document.getElementById('btn-save-company').textContent = 'Update Company';

        const modal = new bootstrap.Modal(document.getElementById('modal-company'));
        modal.show();
    }

    async handleCompanySubmit(e) {
        e.preventDefault();
        const id = document.getElementById('company-form-id').value;

        const payload = {
            name: document.getElementById('company-name').value.trim(),
            industry: document.getElementById('company-industry').value.trim(),
            location: document.getElementById('company-location').value.trim(),
            website: document.getElementById('company-website').value.trim(),
            email: document.getElementById('company-email').value.trim(),
            phone: document.getElementById('company-phone').value.trim(),
            logoUrl: document.getElementById('company-logo').value.trim(),
            contactPerson: document.getElementById('company-contact').value.trim(),
            description: document.getElementById('company-desc').value.trim()
        };

        try {
            const url = id ? `${this.apiBase}/companies/${id}` : `${this.apiBase}/companies`;
            const method = id ? 'PUT' : 'POST';

            const res = await fetch(url, {
                method: method,
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });

            const json = await res.json();
            if (json.success) {
                this.showToast(id ? 'Company updated' : 'Partner company added successfully', 'success');
                bootstrap.Modal.getInstance(document.getElementById('modal-company'))?.hide();
                await this.loadCompanies();
                await this.loadDashboard();
            } else {
                this.showToast(json.message || 'Error saving company', 'error');
            }
        } catch (err) {
            console.error('Error submitting company:', err);
            this.showToast('Network error while saving company', 'error');
        }
    }

    async deleteCompany(id) {
        if (!confirm('Are you sure you want to remove this company? All their job drives will also be deleted.')) return;

        try {
            const res = await fetch(`${this.apiBase}/companies/${id}`, { method: 'DELETE' });
            const json = await res.json();
            if (json.success) {
                this.showToast('Company removed', 'info');
                await this.loadCompanies();
                await this.loadJobs();
                await this.loadDashboard();
            }
        } catch (err) {
            console.error('Error deleting company:', err);
            this.showToast('Failed to delete company', 'error');
        }
    }

    // ================= ANALYTICS & EXPORTS =================
    loadAnalytics() {
        if (!this.stats || !this.stats.departmentStats) return;

        const tbody = document.getElementById('analytics-department-body');
        if (tbody) {
            tbody.innerHTML = this.stats.departmentStats.map(d => {
                let badgeClass = d.percentage >= 80 ? 'bg-success' : (d.percentage >= 60 ? 'bg-primary' : 'bg-warning');
                return `
                    <tr>
                        <td class="fw-bold">${d.department}</td>
                        <td>${d.total}</td>
                        <td><span class="text-success fw-bold">${d.placed}</span></td>
                        <td><span class="badge ${badgeClass} fs-6">${d.percentage.toFixed(1)}%</span></td>
                        <td>
                            <div class="progress" style="height: 8px;">
                                <div class="progress-bar ${badgeClass}" style="width: ${d.percentage}%"></div>
                            </div>
                        </td>
                    </tr>
                `;
            }).join('');
        }
    }

    exportStudentsCsv() {
        const headers = ['ID', 'Roll Number', 'Full Name', 'Email', 'Department', 'Batch', 'CGPA', 'Status', 'Placed Company', 'Placed Package'];
        const rows = this.students.map(s => [
            s.id, `"${s.rollNumber}"`, `"${s.fullName}"`, `"${s.email}"`, s.department, s.batchYear, s.cgpa, s.placementStatus, `"${s.placedCompany || ''}"`, s.placedPackage || ''
        ]);
        this.downloadCsv('Placement_Students_Roster.csv', [headers, ...rows]);
    }

    exportPlacedOffersCsv() {
        const placed = this.students.filter(s => s.placementStatus === 'PLACED');
        const headers = ['Roll Number', 'Student Name', 'Department', 'CGPA', 'Hiring Company', 'Package (CTC in LPA)'];
        const rows = placed.map(s => [
            `"${s.rollNumber}"`, `"${s.fullName}"`, s.department, s.cgpa, `"${s.placedCompany || ''}"`, s.placedPackage || ''
        ]);
        this.downloadCsv('Placement_Offers_Report.csv', [headers, ...rows]);
    }

    exportDrivesCsv() {
        const headers = ['ID', 'Job Title', 'Company', 'Type', 'Package (LPA)', 'Min CGPA', 'Branches', 'Drive Date', 'Status', 'Vacancies'];
        const rows = this.jobs.map(j => [
            j.id, `"${j.title}"`, `"${j.company ? j.company.name : ''}"`, j.jobType, j.ctcPackage, j.minCgpa, `"${j.eligibleBranches}"`, j.driveDate || '', j.status, j.vacancies
        ]);
        this.downloadCsv('Campus_Placement_Drives.csv', [headers, ...rows]);
    }

    downloadCsv(filename, dataRows) {
        const csvContent = 'data:text/csv;charset=utf-8,' + dataRows.map(e => e.join(',')).join('\n');
        const encodedUri = encodeURI(csvContent);
        const link = document.createElement('a');
        link.setAttribute('href', encodedUri);
        link.setAttribute('download', filename);
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        this.showToast(`Exported ${filename}`, 'success');
    }

    // ================= HELPER UTILITIES =================
    populateCompanySelects() {
        const select = document.getElementById('job-company-id');
        if (select) {
            select.innerHTML = '<option value="">Select Partner Company...</option>' +
                this.companies.map(c => `<option value="${c.id}">${c.name} (${c.location || 'India'})</option>`).join('');
        }
    }

    populateJobSelects() {
        const select = document.getElementById('apply-job-id');
        const filterSelect = document.getElementById('apps-filter-job');
        
        const options = this.jobs.map(j => `<option value="${j.id}">${j.title} — ${j.company ? j.company.name : ''} (${j.ctcFormatted || '₹' + j.ctcPackage + ' LPA'})</option>`).join('');
        
        if (select) select.innerHTML = '<option value="">Choose Campus Drive...</option>' + options;
        if (filterSelect) filterSelect.innerHTML = '<option value="">All Job Drives</option>' + options;
    }

    populateStudentSelects() {
        const select = document.getElementById('apply-student-id');
        if (select) {
            select.innerHTML = '<option value="">Select Candidate...</option>' +
                this.students.map(s => `<option value="${s.id}">${s.fullName} (${s.rollNumber} - ${s.department}, CGPA: ${s.cgpa})</option>`).join('');
        }
    }

    async resetDemoData() {
        if (!confirm('Reset placement database to initial default sample data?')) return;
        try {
            const res = await fetch(`${this.apiBase}/dashboard/reset-demo-data`, { method: 'POST' });
            const json = await res.json();
            if (json.success) {
                this.showToast('Demo data reseeded successfully!', 'success');
                await this.loadInitialData();
            }
        } catch (err) {
            console.error('Error resetting demo data:', err);
            this.showToast('Failed to reset demo data', 'error');
        }
    }

    showToast(message, type = 'info') {
        const container = document.getElementById('toast-container');
        if (!container) return;

        const toast = document.createElement('div');
        toast.className = `custom-toast toast-${type}`;
        
        const icon = type === 'success' ? 'fa-circle-check text-success' : (type === 'error' ? 'fa-circle-exclamation text-danger' : 'fa-info-circle text-info');
        toast.innerHTML = `
            <i class="fa-solid ${icon} fa-lg"></i>
            <div>${message}</div>
        `;

        container.appendChild(toast);

        setTimeout(() => {
            toast.style.opacity = '0';
            toast.style.transform = 'translateX(100%)';
            toast.style.transition = 'all 0.3s ease';
            setTimeout(() => toast.remove(), 300);
        }, 3500);
    }

    async handleLogin(e) {
        e.preventDefault();
        const usernameInput = document.getElementById('login-username');
        const passwordInput = document.getElementById('login-password');
        const submitBtn = document.getElementById('btn-login-submit');

        if (!usernameInput || !passwordInput) return;

        const username = usernameInput.value.trim();
        const password = passwordInput.value;

        // Disable button & show spinner state
        if (submitBtn) {
            submitBtn.disabled = true;
            submitBtn.innerHTML = `<span>Signing In...</span> <i class="fa-solid fa-spinner fa-spin"></i>`;
        }

        try {
            const res = await fetch(`${this.apiBase}/auth/login`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ username, password })
            });

            const json = await res.json();
            if (json.success && json.data) {
                localStorage.setItem('adminToken', json.data.token);
                localStorage.setItem('adminUser', JSON.stringify(json.data));
                
                this.showToast('Welcome back, ' + json.data.fullName, 'success');
                
                // Transition UI
                document.getElementById('login-container').classList.add('d-none');
                document.getElementById('app-layout').classList.remove('d-none');
                
                // Update display name
                const displayNameEl = document.getElementById('admin-display-name');
                if (displayNameEl) {
                    displayNameEl.textContent = json.data.fullName;
                }

                // Reset login form
                document.getElementById('form-login').reset();

                // Load all initial data
                await this.loadInitialData();
            } else {
                this.showToast(json.message || 'Invalid username or password', 'error');
                
                // Shake effect on error for premium aesthetic
                const card = document.querySelector('.login-card');
                if (card) {
                    card.style.animation = 'none';
                    card.offsetHeight; // trigger reflow
                    card.style.animation = 'shake 0.5s ease-in-out';
                }
            }
        } catch (err) {
            console.error('Error logging in:', err);
            this.showToast('Network error during authentication', 'error');
        } finally {
            if (submitBtn) {
                submitBtn.disabled = false;
                submitBtn.innerHTML = `<span>Sign In</span> <i class="fa-solid fa-right-to-bracket"></i>`;
            }
        }
    }

    handleLogout() {
        localStorage.removeItem('adminToken');
        localStorage.removeItem('adminUser');
        window.location.reload();
    }
}

// Instantiate global application
const app = new PlacementApp();
