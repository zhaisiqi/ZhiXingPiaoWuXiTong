// 所有的session key都在这里统一定义，可以避免多个功能使用同一个key
export const SESSION_ALL_TRAIN = "SESSION_ALL_TRAIN";
export const SESSION_TICKET_ADMIN_PARAMS = "SESSION_TICKET_ADMIN_PARAMS";

export const SessionStorage = {
    set: function (key, value) {
        sessionStorage.setItem(key, JSON.stringify(value));
    },
    get: function (key) {
        var v = sessionStorage.getItem(key);
        if(v && typeof(v) !== "undefined" && v !== "undefined"){
            return JSON.parse(v);
        }
    },
    remove: function (key) {
        sessionStorage.removeItem(key);
    },
    clear: function () {
        sessionStorage.clear();
    }
}
