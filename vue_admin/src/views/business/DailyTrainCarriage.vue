<template>
    <p>
        <a-space>
            <a-date-picker v-model:value="params.date" valueFormat="YYYY-MM-DD" placeholder="请选择日期" />
            <train-select v-model="params.code" width="200px"></train-select>
            <a-button type="primary" @click="handleQuery()">查找</a-button>
            <a-button type="primary" @click="onAdd">新增</a-button>
        </a-space>
    </p>
    <a-table :dataSource="dailyTrainCarriages"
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
                    <template v-else-if="column.dataIndex === 'seatType'">
                        <span v-for="item in SEAT_TYPE_ARRAY" :key="item.code">
                          <span v-if="item.code === record.seatType">
                            {{item.desc}}
                          </span>
                        </span>
                    </template>
        </template>
    </a-table>
        <a-modal v-model:visible="visible" title="每日车箱" @ok="handleOk"
                 ok-text="确认" cancel-text="取消">
            <a-form :model="dailyTrainCarriage" :label-col="{span: 4}" :wrapper-col="{ span: 20 }">
                        <a-form-item label="日期">
                                    <a-date-picker v-model:value="dailyTrainCarriage.date" valueFormat="YYYY-MM-DD"
                                                   placeholder="请选择日期"/>
                        </a-form-item>
                        <a-form-item label="车次编号">
                                <train-select v-model="dailyTrainCarriage.trainCode" @change="onChangeCode" width="390px"></train-select>
                        </a-form-item>
                        <a-form-item label="箱序">
                                <a-input v-model:value="dailyTrainCarriage.index"/>
                        </a-form-item>
                        <a-form-item label="座位类型">
                                <a-select v-model:value="dailyTrainCarriage.seatType">
                                    <a-select-option v-for="item in SEAT_TYPE_ARRAY" :key="item.code"
                                                     :value="item.code">
                                        {{item.desc}}
                                    </a-select-option>
                                </a-select>
                        </a-form-item>
                        <a-form-item label="排数">
                                <a-input v-model:value="dailyTrainCarriage.rowCount"/>
                        </a-form-item>
            </a-form>
        </a-modal>
</template>

<script setup>
import {defineComponent, ref, onMounted} from 'vue';
import {notification} from "ant-design-vue";
import request from "@/axios/request";
import TrainSelect from "@/components/TrainSelect.vue";

const SEAT_TYPE_ARRAY = window.SEAT_TYPE_ARRAY;
const visible = ref(false);
let dailyTrainCarriage = ref({
    id: undefined,
    date: undefined,
    trainCode: undefined,
    index: undefined,
    seatType: undefined,
    seatCount: undefined,
    rowCount: undefined,
    columnCount: undefined,
    createTime: undefined,
    updateTime: undefined,
});
const params = ref({
    date: undefined,
    code: undefined,
});
const dailyTrainCarriages = ref([]);
// 分页的三个属性名是固定的
const pagination = ref({
    total: 0,
    current: 1,
    pageSize: 10,
});
let loading = ref(false);
const columns = [
    {
        title: '日期',
        dataIndex: 'date',
        key: 'date',
    },
    {
        title: '车次编号',
        dataIndex: 'trainCode',
        key: 'trainCode',
    },
    {
        title: '箱序',
        dataIndex: 'index',
        key: 'index',
    },
    {
        title: '座位类型',
        dataIndex: 'seatType',
        key: 'seatType',
    },
    {
        title: '座位数',
        dataIndex: 'seatCount',
        key: 'seatCount',
    },
    {
        title: '排数',
        dataIndex: 'rowCount',
        key: 'rowCount',
    },
    {
        title: '列数',
        dataIndex: 'columnCount',
        key: 'columnCount',
    },
    {
        title: '操作',
        dataIndex: 'operation'
    }
];

const onAdd = () => {
    dailyTrainCarriage.value = {};
    visible.value = true;
};

const onEdit = (record) => {
    dailyTrainCarriage.value = JSON.parse(JSON.stringify(record));
    visible.value = true;
};

const onDelete = (record) => {
   request.delete("/business/admin/dailyTrainCarriage/delete/" + record.id).then((response) => {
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
    request.post("/business/admin/dailyTrainCarriage/save", dailyTrainCarriage.value).then((response) => {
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
    request.get("/business/admin/dailyTrainCarriage/page", {
        params: {
            date: params.value.date,
            trainCode: params.value.code,
            page: param.page,
            pageSize: param.pageSize
        }
    }).then((response) => {
        loading.value = false;
        let data = response.data;
        if (data.code === 1) {
            dailyTrainCarriages.value = data.data.records;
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