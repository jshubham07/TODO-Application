document.addEventListener("DOMContentLoaded", () => {
    if (!TodoApi.getToken()) {
        TodoApi.redirectToLogin();
        return;
    }

    const state = {
        page: 0,
        size: 10,
        sortBy: "createdAt",
        sortDirection: "desc",
        keyword: "",
        status: "",
        priority: "",
        overdue: false,
        upcoming: false,
        dueDate: ""
    };
    let taskToDelete = null;

    hydrateUser();
    bindEvents();
    refreshDashboard();

    function bindEvents() {
        const menuButton = document.getElementById("menuButton");
        const closeSidebarButton = document.getElementById("closeSidebarButton");
        const sidebarOverlay = document.getElementById("sidebarOverlay");

        document.getElementById("logoutButton").addEventListener("click", () => {
            TodoApi.clearAuth();
            location.href = "login.html";
        });
        menuButton?.addEventListener("click", openSidebar);
        closeSidebarButton?.addEventListener("click", closeSidebar);
        sidebarOverlay?.addEventListener("click", closeSidebar);
        document.addEventListener("keydown", (event) => {
            if (event.key === "Escape") closeSidebar();
        });
        document.getElementById("addTaskButton").addEventListener("click", openCreateModal);
        document.getElementById("closeTaskModal").addEventListener("click", closeTaskModal);
        document.getElementById("taskModal").addEventListener("click", closeOnBackdrop);
        document.getElementById("deleteModal").addEventListener("click", closeOnBackdrop);
        document.getElementById("taskForm").addEventListener("submit", saveTask);
        document.getElementById("searchButton").addEventListener("click", () => {
            state.keyword = document.getElementById("searchInput").value.trim();
            state.page = 0;
            loadTasks();
        });
        document.getElementById("searchInput").addEventListener("keydown", (event) => {
            if (event.key === "Enter") {
                event.preventDefault();
                document.getElementById("searchButton").click();
            }
        });
        ["statusFilter", "priorityFilter", "sortBy", "sortDirection", "overdueFilter"].forEach((id) => {
            document.getElementById(id).addEventListener("change", readFiltersAndLoad);
        });
        document.getElementById("resetFiltersButton").addEventListener("click", resetFilters);
        document.getElementById("prevPageButton").addEventListener("click", () => changePage(-1));
        document.getElementById("nextPageButton").addEventListener("click", () => changePage(1));
        document.getElementById("cancelDeleteButton").addEventListener("click", closeDeleteModal);
        document.getElementById("confirmDeleteButton").addEventListener("click", confirmDelete);
        document.querySelectorAll(".quick-view").forEach((button) => {
            button.addEventListener("click", () => applyQuickView(button.dataset.view));
        });
    }

    function openSidebar() {
        document.getElementById("sidebar")?.classList.add("open");
        document.getElementById("sidebarOverlay")?.classList.remove("hidden");
        document.getElementById("menuButton")?.setAttribute("aria-expanded", "true");
        document.body.classList.add("sidebar-open");
    }

    function closeSidebar() {
        document.getElementById("sidebar")?.classList.remove("open");
        document.getElementById("sidebarOverlay")?.classList.add("hidden");
        document.getElementById("menuButton")?.setAttribute("aria-expanded", "false");
        document.body.classList.remove("sidebar-open");
    }

    function hydrateUser() {
        const user = TodoApi.getUser();
        if (!user) return;
        document.getElementById("userName").textContent = user.fullName;
        document.getElementById("userEmail").textContent = user.email;
        document.getElementById("userAvatar").textContent = user.fullName?.charAt(0)?.toUpperCase() || "U";
    }

    async function refreshDashboard() {
        await Promise.all([loadStatistics(), loadTasks()]);
    }

    async function loadStatistics() {
        try {
            const response = await TaskService.statistics();
            const stats = response.data;
            setText("totalTasks", stats.totalTasks);
            setText("pendingTasks", stats.pendingTasks);
            setText("inProgressTasks", stats.inProgressTasks);
            setText("completedTasks", stats.completedTasks);
            setText("overdueTasks", stats.overdueTasks);
            setText("tasksDueToday", stats.tasksDueToday);
            setText("completionPercentageLabel", `${stats.completionPercentage}%`);
            document.getElementById("completionProgress").style.width = `${stats.completionPercentage}%`;
        } catch (error) {
            TodoNotifications.show(error.message, "error");
        }
    }

    async function loadTasks() {
        showLoading(true);
        try {
            const params = {
                page: state.page,
                size: state.size,
                sortBy: state.sortBy,
                sortDirection: state.sortDirection
            };
            let response;
            if (state.keyword) {
                response = await TaskService.search(state.keyword, params);
            } else if (state.status || state.priority || state.overdue || state.upcoming || state.dueDate) {
                response = await TaskService.filter({
                    ...params,
                    status: state.status,
                    priority: state.priority,
                    overdue: state.overdue || "",
                    upcoming: state.upcoming || "",
                    dueDate: state.dueDate
                });
            } else {
                response = await TaskService.list(params);
            }
            renderTasks(response.data);
        } catch (error) {
            TodoNotifications.show(error.message, "error");
        } finally {
            showLoading(false);
        }
    }

    function renderTasks(pageData) {
        const list = document.getElementById("taskList");
        const empty = document.getElementById("emptyState");
        list.innerHTML = "";
        empty.classList.toggle("hidden", pageData.content.length > 0);
        pageData.content.forEach((task) => list.appendChild(taskCard(task)));
        document.getElementById("pageInfo").textContent = `Page ${pageData.page + 1} of ${Math.max(pageData.totalPages, 1)}`;
        document.getElementById("prevPageButton").disabled = pageData.page === 0;
        document.getElementById("nextPageButton").disabled = pageData.last;
    }

    function taskCard(task) {
        const card = document.createElement("article");
        const overdue = isOverdue(task);
        card.className = `task-card ${task.status === "COMPLETED" ? "completed" : ""}`;
        card.innerHTML = `
            <div class="task-head">
                <h3>${escapeHtml(task.title)}</h3>
                ${task.status === "COMPLETED" ? '<i class="fa-solid fa-circle-check"></i>' : ""}
            </div>
            <p>${task.description ? escapeHtml(task.description) : "No description added."}</p>
            <div class="badges">
                <span class="badge status-${task.status}">${formatEnum(task.status)}</span>
                <span class="badge priority-${task.priority}">${formatEnum(task.priority)}</span>
                ${task.dueDate ? `<span class="badge ${overdue ? "overdue-badge" : ""}"><i class="fa-regular fa-calendar"></i> ${task.dueDate}</span>` : ""}
            </div>
            <div class="task-actions">
                <button data-action="pending"><i class="fa-regular fa-clock"></i> Pending</button>
                <button data-action="progress"><i class="fa-solid fa-spinner"></i> Progress</button>
                <button data-action="complete"><i class="fa-solid fa-check"></i> Complete</button>
                <button data-action="edit"><i class="fa-regular fa-pen-to-square"></i> Edit</button>
                <button class="delete" data-action="delete"><i class="fa-regular fa-trash-can"></i> Delete</button>
            </div>
        `;
        card.querySelector('[data-action="pending"]').addEventListener("click", () => changeStatus(task.taskId, "PENDING"));
        card.querySelector('[data-action="progress"]').addEventListener("click", () => changeStatus(task.taskId, "IN_PROGRESS"));
        card.querySelector('[data-action="complete"]').addEventListener("click", () => changeStatus(task.taskId, "COMPLETED"));
        card.querySelector('[data-action="edit"]').addEventListener("click", () => openEditModal(task));
        card.querySelector('[data-action="delete"]').addEventListener("click", () => openDeleteModal(task.taskId));
        return card;
    }

    async function changeStatus(taskId, status) {
        try {
            await TaskService.updateStatus(taskId, status);
            TodoNotifications.show("Task status updated");
            await refreshDashboard();
        } catch (error) {
            TodoNotifications.show(error.message, "error");
        }
    }

    function openCreateModal() {
        TodoValidation.clearErrors();
        document.getElementById("taskModalTitle").textContent = "Add task";
        document.getElementById("taskForm").reset();
        document.getElementById("taskId").value = "";
        document.getElementById("taskStatus").value = "PENDING";
        document.getElementById("taskPriority").value = "MEDIUM";
        document.getElementById("taskModal").classList.remove("hidden");
    }

    function openEditModal(task) {
        TodoValidation.clearErrors();
        document.getElementById("taskModalTitle").textContent = "Edit task";
        document.getElementById("taskId").value = task.taskId;
        document.getElementById("taskTitle").value = task.title;
        document.getElementById("taskDescription").value = task.description || "";
        document.getElementById("taskStatus").value = task.status;
        document.getElementById("taskPriority").value = task.priority;
        document.getElementById("taskDueDate").value = task.dueDate || "";
        document.getElementById("taskModal").classList.remove("hidden");
    }

    async function saveTask(event) {
        event.preventDefault();
        const taskId = document.getElementById("taskId").value;
        const payload = {
            title: document.getElementById("taskTitle").value.trim(),
            description: document.getElementById("taskDescription").value.trim() || null,
            status: document.getElementById("taskStatus").value,
            priority: document.getElementById("taskPriority").value,
            dueDate: document.getElementById("taskDueDate").value || null
        };
        if (!TodoValidation.validateTask(payload)) return;
        try {
            if (taskId) {
                await TaskService.update(taskId, payload);
                TodoNotifications.show("Task updated");
            } else {
                await TaskService.create(payload);
                TodoNotifications.show("Task created");
            }
            closeTaskModal();
            await refreshDashboard();
        } catch (error) {
            TodoNotifications.show(error.message, "error");
        }
    }

    function openDeleteModal(taskId) {
        taskToDelete = taskId;
        document.getElementById("deleteModal").classList.remove("hidden");
    }

    function closeDeleteModal() {
        taskToDelete = null;
        document.getElementById("deleteModal").classList.add("hidden");
    }

    async function confirmDelete() {
        if (!taskToDelete) return;
        try {
            await TaskService.remove(taskToDelete);
            TodoNotifications.show("Task deleted");
            closeDeleteModal();
            await refreshDashboard();
        } catch (error) {
            TodoNotifications.show(error.message, "error");
        }
    }

    function readFiltersAndLoad() {
        state.status = document.getElementById("statusFilter").value;
        state.priority = document.getElementById("priorityFilter").value;
        state.sortBy = document.getElementById("sortBy").value;
        state.sortDirection = document.getElementById("sortDirection").value;
        state.overdue = document.getElementById("overdueFilter").checked;
        state.page = 0;
        loadTasks();
    }

    function resetFilters() {
        Object.assign(state, {
            page: 0,
            keyword: "",
            status: "",
            priority: "",
            overdue: false,
            upcoming: false,
            dueDate: "",
            sortBy: "createdAt",
            sortDirection: "desc"
        });
        document.getElementById("searchInput").value = "";
        document.getElementById("statusFilter").value = "";
        document.getElementById("priorityFilter").value = "";
        document.getElementById("sortBy").value = "createdAt";
        document.getElementById("sortDirection").value = "desc";
        document.getElementById("overdueFilter").checked = false;
        setQuickActive("all");
        loadTasks();
    }

    function applyQuickView(view) {
        resetFilterStateOnly();
        setQuickActive(view);
        if (view === "overdue") {
            state.overdue = true;
            document.getElementById("overdueFilter").checked = true;
            TodoNotifications.show("Showing overdue tasks");
        }
        if (view === "today") {
            state.dueDate = getLocalDateString(new Date());
            TodoNotifications.show("Showing tasks due today");
        }
        if (view === "upcoming") {
            state.upcoming = true;
            TodoNotifications.show("Showing upcoming tasks");
        }
        if (view === "all") {
            TodoNotifications.show("Showing all tasks");
        }
        closeSidebar();
        loadTasks();
    }

    function resetFilterStateOnly() {
        Object.assign(state, {page: 0, keyword: "", status: "", priority: "", overdue: false, upcoming: false, dueDate: ""});
        document.getElementById("searchInput").value = "";
        document.getElementById("statusFilter").value = "";
        document.getElementById("priorityFilter").value = "";
        document.getElementById("overdueFilter").checked = false;
    }

    function setQuickActive(view) {
        document.querySelectorAll(".quick-view").forEach((button) => {
            button.classList.toggle("active", button.dataset.view === view);
        });
    }

    function changePage(delta) {
        state.page = Math.max(0, state.page + delta);
        loadTasks();
    }

    function closeTaskModal() {
        document.getElementById("taskModal").classList.add("hidden");
    }

    function closeOnBackdrop(event) {
        if (event.target.id === "taskModal") closeTaskModal();
        if (event.target.id === "deleteModal") closeDeleteModal();
    }

    function showLoading(loading) {
        document.getElementById("loadingState").classList.toggle("hidden", !loading);
        document.getElementById("taskList").classList.toggle("hidden", loading);
    }

    function setText(id, value) {
        document.getElementById(id).textContent = value;
    }

    function formatEnum(value) {
        return value.replace("_", " ").toLowerCase().replace(/\b\w/g, (letter) => letter.toUpperCase());
    }

    function isOverdue(task) {
        return task.dueDate && task.status !== "COMPLETED" && task.dueDate < getLocalDateString(new Date());
    }

    function getLocalDateString(date) {
        const year = date.getFullYear();
        const month = String(date.getMonth() + 1).padStart(2, "0");
        const day = String(date.getDate()).padStart(2, "0");
        return `${year}-${month}-${day}`;
    }

    function escapeHtml(value) {
        return String(value)
            .replaceAll("&", "&amp;")
            .replaceAll("<", "&lt;")
            .replaceAll(">", "&gt;")
            .replaceAll('"', "&quot;")
            .replaceAll("'", "&#039;");
    }
});
