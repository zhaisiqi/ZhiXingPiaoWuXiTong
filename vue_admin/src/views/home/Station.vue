<template>
    <p>
        <a-space>
            <a-button type="primary" @click="handleQuery()">刷新</a-button>
                            <a-button type="primary" @click="onAdd">新增</a-button>
        </a-space>
    </p>
    <a-table :dataSource="stations"
             :columns="columns"
             :pagination="pagination"
             @change="handleTableChange"
             :loading="loading">
        <template #bodyCell="{ column, record }">
            <template v-if="column.dataIndex === 'operation'">
                    <a-space>
                        <a-popconfirm
                                title="删除后不可恢复，确认删除?"
                                @confirm="onDelete(record)"
                                ok-text="确认" cancel-text="取消">
                            <a style="color: red">删除</a>
                        </a-popconfirm>
                        <a @click="onEdit(record)">编辑</a>
                    </a-space>
            </template>
        </template>
    </a-table>
        <a-modal v-model:visible="visible" title="车站" @ok="handleOk"
                 ok-text="确认" cancel-text="取消">
            <a-form :model="station" :label-col="{span: 4}" :wrapper-col="{ span: 20 }">
                        <a-form-item label="站名">
                                <a-input v-model:value="station.name"/>
                        </a-form-item>
                        <a-form-item label="站名拼音">
                                <a-input v-model:value="station.namePinyin" disabled/>
                        </a-form-item>
                        <a-form-item label="拼音首字母">
                                <a-input v-model:value="station.namePy" disabled/>
                        </a-form-item>
            </a-form>
        </a-modal>
</template>

<script setup>
import {defineComponent, ref, onMounted,watch} from 'vue';
import {notification} from "ant-design-vue";
import request from "@/axios/request"
import {pinyin} from "pinyin-pro";

const visible = ref(false);
let station = ref({
    id: undefined,
    name: undefined,
    namePinyin: undefined,
    namePy: undefined,
    createTime: undefined,
    updateTime: undefined,
});
const stations = ref([]);
// 分页的三个属性名是固定的
const pagination = ref({
    total: 0,
    current: 1,
    pageSize: 10,
});
let loading = ref(false);
const columns = [
    {
        title: '站名',
        dataIndex: 'name',
        key: 'name',
    },
    {
        title: '站名拼音',
        dataIndex: 'namePinyin',
        key: 'namePinyin',
    },
    {
        title: '站名拼音首字母',
        dataIndex: 'namePy',
        key: 'namePy',
    },
    {
        title: '操作',
        dataIndex: 'operation'
    }
];
watch(() => station.value.name, () => {
  if (station.value.name !== "" && station.value.name != undefined) {
    station.value.namePinyin = pinyin(station.value.name, { toneType: "none" }).replaceAll(" ", "");
    station.value.namePy = pinyin(station.value.name, { pattern: "first", toneType: "none" }).replaceAll(" ", "");
  }
});

const onAdd = () => {
    station.value = {};
    visible.value = true;
};

const onEdit = (record) => {
    station.value = JSON.parse(JSON.stringify(record));
    visible.value = true;
};

const onDelete = (record) => {
   request.delete("/business/admin/station/delete/" + record.id).then((response) => {
        const data = response.data;
        if (data.code === 1) {
            notification.success({description: "删除成功！"});
            handleQuery({
                page: pagination.value.current,
                pageSize: pagination.value.pageSize,
            });
        } else {
            notification.error({description: data.message});
        }
    });
};

const handleOk = () => {
    request.post("/business/admin/station/save", station.value).then((response) => {
        let data = response.data;
        if (data.code === 1) {
            notification.success({description: "保存成功！"});
            visible.value = false;
            handleQuery({
                page: pagination.value.current,
                pageSize: pagination.value.pageSize
            });
        } else {
            notification.error({description: data.message});
        }
    });
};

const handleQuery = (param) => {
    if (!param) {
        param = {
            page: 1,
            pageSize: pagination.value.pageSize
        };
    }
    loading.value = true;
    request.get("/business/admin/station/page", {
        params: {
            page: param.page,
            pageSize: param.pageSize
        }
    }).then((response) => {
        console.log("查询到的数据",response.data.data.records);
        loading.value = false;
        let data = response.data;
        if (data.code === 1) {
            stations.value = data.data.records;
            // 设置分页控件的值
            pagination.value.current = param.page;
            pagination.value.total = data.data.total;
        } else {
            notification.error({description: data.message});
        }
    });
};

const handleTableChange = (pagination) => {
    // console.log("看看自带的分页参数都有啥：" + pagination);
    handleQuery({
        page: pagination.current,
        pageSize: pagination.pageSize
    });
};

onMounted(() => {
    handleQuery({
        page: 1,
        pageSize: pagination.value.pageSize
    });
});
</script>