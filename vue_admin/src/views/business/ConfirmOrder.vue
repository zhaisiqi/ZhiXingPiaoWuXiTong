<template>
    <p>
        <a-space>
            <a-input-search v-model:value="mobile" placeholder="请输入手机号" style="width: 220px"@search="handleQuery()"/>
            <a-button type="primary" @click="handleQuery()">刷新</a-button>
        </a-space>
    </p>
    <a-table :dataSource="confirmOrders"
             :columns="columns"
             :pagination="pagination"
             @change="handleTableChange"
             :loading="loading">
        <template #bodyCell="{column,record}">
            <template v-if="column.key === 'passengerNames'">
                <span>{{ formatePassengerNames(record.passengerNames) }}</span>
            </template>
            <template v-if="column.key === 'passengerTypes'"> 
                <span>{{ formatePassengerTypes(record.passengerTypes) }}</span>
            </template>
            <template v-if="column.key === 'status'"> 
                <span>{{ formateStatus(record.status)}}</span>
            </template>
        </template>     
    </a-table>
</template>

<script setup>
import {defineComponent, ref, onMounted} from 'vue';
import {notification} from "ant-design-vue";
import request from "@/axios/request"

let mobile = ref()
const confirmOrders = ref([]);
// 分页的三个属性名是固定的
const pagination = ref({
    total: 0,
    current: 1,
    pageSize: 10,
});
//格式化乘客姓名的方法
const formatePassengerNames = (passengerNames) => {
    if(!passengerNames || !Array.isArray(passengerNames)){
        return '-';
    }
    return passengerNames.join('、');
};
//格式化乘客类型的方法
const formatePassengerTypes = (passengerTypes) => {
    if(!passengerTypes || !Array.isArray(passengerTypes)){
        return '-';
    }
    //将乘客类型转为对应的描述
    const passengerTypeMap = {
        '1': '成人票',
        '2': '儿童票',
        '3': '学生票',
    }
    if(passengerTypes.length === 1){
        return passengerTypeMap[passengerTypes];
    }
    return passengerTypes.map(item => passengerTypeMap[item]).join('、');
};
//格式化状态
const formateStatus = (status) => {
   const statusMap = {
        'S': '成功',
        'P': '处理中',
        'F': '失败',
        'I': '初始化'
   };
   return statusMap[status] || '-';
}
let loading = ref(false);
const columns = [
    {
        title: '订单号',
        dataIndex: 'id',
        key: 'id',
    },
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
        title: '出发站',
        dataIndex: 'start',
        key: 'start',
    },
    {
        title: '出发时间',
        dataIndex: 'startTime',
        key: 'startTime',
    },
    {
        title: '到达站',
        dataIndex: 'end',
        key: 'end',
    },
    {
        title: '到达时间',
        dataIndex: 'endTime',
        key: 'endTime',

    },
    {
        title: '总张数',
        dataIndex: 'ticketCount',
        key: 'ticketCount',
    },
    {
        title: '乘客姓名',
        dataIndex: 'passengerNames',
        key: 'passengerNames',

    },
    {
        title: '乘客类型',
        dataIndex: 'passengerTypes',
        key: 'passengerTypes',

    },
    {
        title: '订单状态',
        dataIndex: 'status',
        key: 'status',
    },
    {
        title:'下单手机号',
        dataIndex: 'mobile',
        key: 'mobile',
    },
    {
        title:'下单时间',
        dataIndex: 'createTime',
        key: 'createTime',
    },
];

const handleQuery = (param) => {
    if(mobile.value && mobile.value.trim().length !== 11){
        notification.error({description: "手机号格式不正确！"});
    }
    if (!param) {
        param = {
            page: 1,
            pageSize: pagination.value.pageSize
        };
    }
    const params = {
        page: param.page,
        pageSize: param.pageSize,
    }
    if(mobile.value && mobile.value.trim().length === 11){
        params.mobile = mobile.value.trim();
    }
    loading.value = true;
    request.get("/business/admin/confirmOrder/page", {
        params
    }).then((response) => {
        loading.value = false;
        let data = response.data;
        mobile.value = ''
        if (data.code === 1) {
            confirmOrders.value = data.data.records;
            // 设置分页控件的值
            pagination.value.current = param.page;
            pagination.value.total = data.data.total;
        } else {
            notification.error({description: data.message});
        }
    });
};
//更改页面，会进行修改页面的参数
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