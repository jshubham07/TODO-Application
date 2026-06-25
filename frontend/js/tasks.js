const TaskService = (() => {
    function list(params) {
        return TodoApi.request(`/tasks${TodoApi.buildQuery(params)}`);
    }

    function search(keyword, params) {
        return TodoApi.request(`/tasks/search${TodoApi.buildQuery({keyword, ...params})}`);
    }

    function filter(params) {
        return TodoApi.request(`/tasks/filter${TodoApi.buildQuery(params)}`);
    }

    function statistics() {
        return TodoApi.request("/tasks/statistics");
    }

    function create(task) {
        return TodoApi.request("/tasks", {method: "POST", body: task});
    }

    function update(taskId, task) {
        return TodoApi.request(`/tasks/${taskId}`, {method: "PUT", body: task});
    }

    function remove(taskId) {
        return TodoApi.request(`/tasks/${taskId}`, {method: "DELETE"});
    }

    function updateStatus(taskId, status) {
        return TodoApi.request(`/tasks/${taskId}/status`, {method: "PATCH", body: {status}});
    }

    return {
        list,
        search,
        filter,
        statistics,
        create,
        update,
        remove,
        updateStatus
    };
})();
