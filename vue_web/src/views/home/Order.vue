<template>
    <div class="order-train">
        <div class="order-train-content">
            <div class="order-train-logo">
                <span>列车信息（以下余票信息仅供参考）</span>
            </div>
            <div class="order-train-main">
                <div class="order-train-Code">
                    <span class="order-train-text">{{ dailyTrainTicket.date }}</span>&nbsp;&nbsp;
                    <span class="order-train-text">{{ dailyTrainTicket.trainCode }}</span>次&nbsp;
                    <span class="order-train-text">{{ dailyTrainTicket.start }}</span>
                    <span class="order-train-text">({{ dailyTrainTicket.startTime }}开)</span>&nbsp;
                    <span class="order-train-text">——</span>&nbsp;
                    <span class="order-train-text">{{ dailyTrainTicket.end }}</span>
                    <span class="order-train-text">({{ dailyTrainTicket.endTime }}到)</span>&nbsp;
                </div>
                <div>
                    <div class="order-train-ticket">
                        <span v-for="item in seatTypes" :key="item.type">
                            <span>{{ item.desc }}</span>&nbsp;&nbsp;
                            (
                            <span class="order-train-ticket-text">￥{{ item.price }}</span>&nbsp;
                            )
                            <span class="order-train-ticket-text">{{ item.count
                            }}</span>&nbsp;张票&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
                        </span>
                    </div>
                    <div>
                        <span class="order-train-info-text">*以上价格仅作参考。具体票价以您确认支付时实际购买的价格为准。</span>
                    </div>
                </div>

            </div>
        </div>
        <div class="order-passenger-content">
            <div class="order-train-logo">
                <span>乘客信息（填写说明）</span>
            </div>
            <div class="order-train-main">
                <div class="order-train-passenger">
                    <user-outlined /> 乘车人
                    <div class="order-train-passenger-content">
                        <a-checkbox-group v-model:value="passengersCheckedList" :options="passengerOptions" />
                    </div>
                </div>
                <div class="order-tickets">
                    <a-table :dataSource="tickets" :columns="columnsWithOp" :pagination="false">
                        <template #bodyCell="{ column, record }">
                            <template v-if="column.dataIndex === 'passengerType'">
                                <a-select v-model:value="record.passengerType" style="width: 200px">
                                    <a-select-option v-for="item in PASSENGER_TYPE_ARRAY" :key="item.code"
                                        :value="item.code">
                                        {{ item.desc }}
                                    </a-select-option>
                                </a-select>
                            </template>
                            <template v-if="column.dataIndex === 'seatTypeCode'">
                                <a-select v-model:value="record.seatTypeCode" style="width: 200px">
                                    <a-select-option v-for="item in seatTypes" :key="item.code" :value="item.code">
                                        {{ item.desc }}
                                    </a-select-option>
                                </a-select>
                            </template>
                            <template v-if="column.dataIndex === 'operation'">
                                <a-space>
                                    <a-popconfirm title="删除后不可恢复，确认删除?" @confirm="onDelete(record)" ok-text="确认"
                                        cancel-text="取消">
                                        <a style="color: red">删除</a>
                                    </a-popconfirm>
                                </a-space>
                            </template>
                        </template>
                    </a-table>
                </div>
                <div class="order-footer">
                    <p>提交订单表示已经阅读并同意《国铁集团铁路旅客运输规程》《服务条款》</p>
                    <div class="order-submit">
                        <a-button type="danger" @click="finishCheckPassenger" size="large">提交订单</a-button>
                    </div>
                </div>
                <a-modal v-model:visible="visible" title="请核对以下信息" style="top: 50px; width: 800px; " ok-text="确认"
                    cancel-text="取消" @ok="showFirstImageCodeModal">
                    <a-table :dataSource="tickets" :columns="columnsWithoutOp" :pagination="false">
                        <template #bodyCell="{ column, record }">
                            <template v-if="column.dataIndex === 'passengerType'">
                                <template v-for="item in PASSENGER_TYPE_ARRAY" :key="item.code">
                                    <span v-if="item.code === record.passengerType">{{ item.desc }}</span>
                                </template>
                            </template>
                            <template v-if="column.dataIndex === 'seatTypeCode'">
                                <template v-for="item in seatTypes" :key="item.code">
                                    <span v-if="item.code === record.seatTypeCode">{{ item.desc }}</span>
                                </template>
                            </template>
                        </template>
                    </a-table>
                    <div style="margin-top: 15px;">
                        <div v-if="chooseSeatType === 0" style="color: red;">
                            您购买的车票不支持选座
                            <div>12306规则：只有全部是一等座或全部是二等座才支持选座</div>
                            <div>12306规则：余票小于一定数量时，不允许选座（本项目以20为例）</div>
                        </div>
                        <div v-else style="text-align: center">
                            <a-switch class="choose-seat-item" v-for="item in SEAT_COL_ARRAY" :key="item.code"
                                v-model:checked="chooseSeatObj[item.code + '1']" :checked-children="item.desc"
                                :un-checked-children="item.desc" />
                            <div v-if="tickets.length > 1">
                                <a-switch class="choose-seat-item" v-for="item in SEAT_COL_ARRAY" :key="item.code"
                                    v-model:checked="chooseSeatObj[item.code + '2']" :checked-children="item.desc"
                                    :un-checked-children="item.desc" />
                            </div>
                            <div style="color: #999999">提示：您可以选择{{ tickets.length }}个座位</div>
                        </div>
                    </div>
                </a-modal>
                <a-modal v-model:visible="imageFirstImageCodeModalVisible" :title="null" :closable="false" ok-text="确认"
                    cancel-text="取消" style="top: 50px; width: 400px" @ok="validFirstImageCode" @cancel="handleCancel">
                    <p style="text-align: center; font-weight: bold; font-size: 18px">请输入验证码！</p>
                    <p>
                        <a-input v-model:value="firstImageCodeTarget" placeholder="验证码">
                            <template #suffix>
                                {{ firstImageCodeSourceA }} + {{ firstImageCodeSourceB }}
                            </template>
                        </a-input>
                    </p>
                </a-modal>
                <a-modal v-model:visible="imageSecondImageCodeModalVisible" :title="null" :closable="false"
                    class="custom-modal" :ok-button-props="{
                        type: 'danger',     // 红色
                        loading: loading,
                        disabled: loading
                    }" :ok-text="okText" cancel-text="取消" style="top: 50px; width: 400px" @ok="handleOk"
                    @cancel="handleCancel">
                    <p style="text-align: center; font-weight: bold; font-size: 18px">请输入验证码！</p>
                    <p>
                        <a-input v-model:value="imageCode" placeholder="图片验证码">
                            <template #suffix>
                                <img v-show="!!imageCodeSrc" :src="imageCodeSrc" alt="验证码"
                                    v-on:click="loadImageCode()" />
                            </template>
                        </a-input>
                    </p>
                </a-modal>
                <a-modal v-model:visible="lineModalVisible" :title="排队购票" :footer="null" :maskClosable="false"
                    :closable="false" style="top: 50px; width: 400px">
                    <div class="book-line">
                        <loading-outlined /> 您前面还有{{ confirmOrderLineCount }}位用户在购票，排队中，请稍候...
                    </div>
                </a-modal>
            </div>
        </div>
    </div>
</template>

<script setup>
import { SessionStorage, SESSION_ORDER } from '@/utils/sessionStorage';
import { ref, onMounted, reactive, watch, computed } from 'vue';
import request from '@/axios/request'
import { notification } from 'ant-design-vue';
import { UserOutlined, CoffeeOutlined } from '@ant-design/icons-vue';
import { cloneDeep, first, isEmpty, template } from 'lodash';
import { useRouter } from 'vue-router';
import dayjs from 'dayjs';
import {v4 as uuidv4} from 'uuid';
var dailyTrainTicket = reactive({
    id: '',
    date: '',
    trainCode: '',
    start: '',
    startTime: '',
    end: '',
    endTime: '',
    swzNum: '',
    swzPrice: '',
    tzNum: '',
    tzPrice: '',
    zyNum: '',
    zyPrice: '',
    zeNum: '',
    zePrice: '',
    grNum: '',
    grPrice: '',

})
const ticket = ref({
    passengerIndex: undefined,
    passengerId: undefined,
    passengerType: undefined,
    seatTypeCode: undefined,
    passengerName: undefined,
    passengerIdCard: undefined,
}
)
const okText = ref('下单');
const loading = ref(false);
const PASSENGER_TYPE_ARRAY = window.PASSENGER_TYPE_ARRAY;
/* ------------------- 验证码 --------------------- */
//第二层验证码：后端生成验证码图片然后使用，在将用户输入的验证码传递到后端进行校验
const imageFirstImageCodeModalVisible = ref();
const imageSecondImageCodeModalVisible = ref();
const imageCodeToken = ref();
const imageCodeSrc = ref();
const imageCode = ref();
//第一层验证码:纯前端生成验证码
const firstImageCodeTarget = ref();
const firstImageCodeSourceA = ref(0);
const firstImageCodeSourceB = ref(0);
const columns = [
    {
        title: '序号',
        dataIndex: 'passengerIndex',
        key: 'passengerIndex',
    },
    {
        title: '乘客姓名',
        dataIndex: 'passengerName',
        key: 'passengerName',
    },
    {
        title: '身份证',
        dataIndex: 'passengerIdCard',
        key: 'passengerIdCard',
    },
    {
        title: '票种',
        dataIndex: 'passengerType',
        key: 'passengerType',
    },
    {
        title: '座位类型',
        dataIndex: 'seatTypeCode',
        key: 'seatTypeCode',
    },
    {
        title: '操作',
        dataIndex: 'operation'
    }
];
const router = useRouter()
//带操作的列
const columnsWithOp = columns
//不带操作的列
const columnsWithoutOp = columns.filter(item => item.dataIndex !== 'operation')
const passengers = ref([])
const passengersCheckedList = ref([])
const passengerOptions = ref([])
const tickets = ref([])
const visible = ref(false)
const storedData = SessionStorage.get(SESSION_ORDER) || {};
const lineModalVisible = ref(false)
const confirmOrder = ref()
const confirmOrderLineCount = ref(-1);
//0：不支持选座；1：选一等座；2：选二等座
const chooseSeatType = ref(0)
//根据座位类型计算出对应的列，比如要选的是一等座，就筛选出ACDF，要选的是二等座，就筛选出ABCDF
//Vue 的 computed 计算属性只有在它的依赖项（即内部使用的响应式数据）发生变化时，才会重新计算
const SEAT_COL_ARRAY = computed(() => {
    return window.SEAT_COL_ARRAY.filter(item => item.type === chooseSeatType.value)
})
//获取座位的列
const chooseSeatObj = ref({})
watch(() => SEAT_COL_ARRAY.value, () => {
    chooseSeatObj.value = {}
    for (let i = 1; i <= 2; i++) {
        SEAT_COL_ARRAY.value.forEach(item => {
            chooseSeatObj.value[item.code + i] = false
        })
    }
}, { immediate: true })
// 1、如果是 Date 对象，格式化成 "HH:mm"
Object.assign(dailyTrainTicket, {
    ...storedData,
    startTime: storedData.startTime ? formatTime(storedData.startTime) : "",
    endTime: storedData.endTime ? formatTime(storedData.endTime) : "",
});

//2、初始化座位类型
const SEAT_TYPE = window.SEAT_TYPE;
const seatTypes = [];
for (let KEY in SEAT_TYPE) {
    let key = KEY.toLowerCase();
    if (dailyTrainTicket[key] >= 0) {
        seatTypes.push({
            type: KEY,
            code: SEAT_TYPE[KEY]["code"],
            desc: SEAT_TYPE[KEY]["desc"],
            count: dailyTrainTicket[key],
            price: dailyTrainTicket[key + 'Price'],
        })
    }
}

// 3、格式化函数（Date → "HH:mm"）
function formatTime(date) {
    if (!date) return "";
    if (typeof date === "string") {
        // 如果是 "09:45:00" 这样的字符串，直接截取
        return date.substring(0, 5);
    }
    // 如果是 Date 对象，格式化成 "HH:mm"
    return date.toTimeString().substring(0, 5);
}

//4、查询乘客信息
const handleQueryPassenger = () => {
    request.get("/member/passenger/queryPassengers").then(res => {
        if (res.data.code === 1) {
            passengers.value = res.data.data.records;
            //进行判断返回的数据是不是数组的类型，如果是数组的类型则进行重构数组
            const list = Array.isArray(res.data.data.records) ? res.data.data.records : [];
            passengerOptions.value = list.map(item => {
                return {
                    label: item.name,
                    value: item
                }
            })
            console.log("查询的乘客信息", passengerOptions.value);
        } else {
            notification.error({ description: res.data.message });
        }
    })
}

//5、购票列表的构造,当复选框中数据发生改变时，重新构造数据
watch(() => passengersCheckedList.value, (newValue, oldValue) => {
    //首先清空数据
    tickets.value = [];
    //遍历新数据,index从0开始
    tickets.value = newValue.map((item, index) => {
        return {
            passengerIndex: index + 1,
            passengerId: item.id,
            passengerType: item.type,
            seatTypeCode: seatTypes[0].code,
            passengerName: item.name,
            passengerIdCard: item.idCard,
        }
    })
})

//6、在点击删除的时候进行删除该条购票的信息
const onDelete = (record) => {
    //删除的记录
    console.log("删除的记录", record);
    //当点击删除以后，复选框中也要删除该条的记录
    passengersCheckedList.value = passengersCheckedList.value.filter(item => item.id !== record.passengerId)
}

//7、在点击提交订单的事件处理函数
const finishCheckPassenger = () => {
    //(1)一个用户最多只能购买为5个客户同时购买车票
    if (tickets.value.length > 5) {
        notification.error({ description: "最多只能选择5张车票" });
        return;
    }
    //(2)在提交订单的时候进行判断余票是否充足，如果不充足则进行提示
    //基本的逻辑是使用用户购票的列表进行遍历查询，找到与之对应的座位类型对应的数据，然后扣除，当然这个扣除是虚假的，因为用户可以取消订单
    //2.1创建一个座位信息列表的临时变量，用于判断用户购票数量超过余票的数量
    let seatTypesTemp = cloneDeep(seatTypes);
    //2.2进行遍历用户的购票的数据信息
    for (let i = 0; i < tickets.value.length; i++) {
        const ticket = tickets.value[i];
        //2.3遍历座位信息列表
        for (let j = 0; j < seatTypesTemp.length; j++) {
            const seatType = seatTypesTemp[j];
            //2.4判断用户选择的座位类型是否和当前座位信息列表中的座位类型一致，如果一致则对座位信息列表中的座位数量进行减1
            if (ticket.seatTypeCode === seatType.code) {
                seatType.count = seatType.count - 1;
                if (seatType.count < 0) {
                    //2.5如果座位数量小于0，则提示用户
                    notification.error({ description: seatType.desc + '余票不足' });
                    return;
                }
            }
        }
    }
    console.log("前端余票校验通过，用户可以正常购买车票！")
    //2.6 当用户可以正常购买的时候就显示模态框
    visible.value = true
    //(3) 根据刚才用户选择的座位信息，进行判断用户是选择的是一等座还是二等座，还是一二等座（不支持选座）
    //西安筛选出购票列表中的所有的座位类型，比如说是四张表：[1, 1, 2, 2]
    let ticketSeatTypeCodes = [];
    for (let i = 0; i < tickets.value.length; i++) {
        ticketSeatTypeCodes.push(tickets.value[i].seatTypeCode);
    }
    //3.1对数组中重复的元素进行去重，然后判断数组的长度，如果数组的长度为1，则说明用户选择的为一等座或二等座，可以进行选座，若数组的长度不为1，则说明用户选择了两个及两个以上的座位，则不支持选座
    const ticketSeatTypeCodeSet = Array.from(new Set(ticketSeatTypeCodes));
    if (ticketSeatTypeCodeSet.length !== 1) {
        console.log("不支持选座");
        chooseSeatType.value = 0;
    } else {
        if (ticketSeatTypeCodeSet[0] === SEAT_TYPE.YDZ.code) {
            console.log("一等座选座")
            chooseSeatType.value = SEAT_TYPE.YDZ.code;
        } else if (ticketSeatTypeCodeSet[0] === SEAT_TYPE.EDZ.code) {
            console.log("二等座选座")
            chooseSeatType.value = SEAT_TYPE.EDZ.code;
        } else {
            console.log("不是一等座或二等座，不支持选座！");
            chooseSeatType.value = 0;
        }
    }
    //4 余票小于10张，则不支持选座
    if (chooseSeatType.value !== 0) {
        //获取该趟车次的座位信息
        for (let i = 0; i < seatTypes.length; i++) {
            let seatType = seatTypes[i];
            if (ticketSeatTypeCodeSet[0] == seatType.code) {
                if (seatType.count < 10) {
                    notification.error({ description: "余票不足10张，不支持选座！" })
                    chooseSeatType.value = 0;
                    break;
                }
            }
        }
    }
}

//8、在组件加载时查询
onMounted(() => {
    handleQueryPassenger();
})
//9、加载第一层验证码的信息
const loadFirstImageCode = () => {
    //第一个数的范围为11-20的整数
    firstImageCodeSourceA.value = Math.floor(Math.random() * 10 + 1) + 10;
    //第二个数的范围为21-30的整数
    firstImageCodeSourceB.value = Math.floor(Math.random() * 10 + 1) + 20;
}
//10.显示第一个纯前端的验证码的模态框
const showFirstImageCodeModal = () => {
    firstImageCodeTarget.value = "";
    loadFirstImageCode();
    imageFirstImageCodeModalVisible.value = true;
};
//11.进行校验第一层验证码的输入信息然后进行显示第二层验证码
const validFirstImageCode = () => {
    if (parseInt(firstImageCodeTarget.value) === parseInt(firstImageCodeSourceA.value + firstImageCodeSourceB.value)) {
        imageFirstImageCodeModalVisible.value = false;
        imageCode.value = ""
        loadImageCode();
        imageSecondImageCodeModalVisible.value = true;
    }
    else {
        notification.error({ description: "验证码错误！" });
    }
};
//12、加载后端的图形验证码
const loadImageCode = () => {
    imageCodeToken.value = uuidv4().substring(0,8);
    request.get(`/business/kaptcha/imageCode/${imageCodeToken.value}`).then(res => {
        if (res.data.code == 1) {
            console.log("获取图形验证码成功！");
        }
        // 拼接图片URL（注意：这里是图片URL，不是API请求）
        imageCodeSrc.value = `${process.env.VUE_APP_SERVER_URL}/business/kaptcha/imageCode/${imageCodeToken.value}`;
    });
};

//13、在输入验证码之后，进行下单的真正的流程
const handleOk = () => {
    if (isEmpty(imageCode.value)) {
        notification.error({ description: "请输入验证码" });
        return;
    }
    loading.value = true;
    okText.value = "下单中...";
    //1.设置每张票的座位
    //先清空购票列表的座位，有可能之前选了并设置座位了，又重新选择一遍
    for (let i = 0; i < tickets.value.length; i++) {
        tickets.value[i].seat = null;
    }
    let i = -1;
    //要么不选座位，要么选的座位数应该等于购票数
    for (let key in chooseSeatObj.value) {
        if (chooseSeatObj.value[key]) {
            i++;
            if (i > tickets.value.length - 1) {
                notification.error({ description: "所选座位数大于购票数" });
                return;
            }
            tickets.value[i].seat = key;
        }
    }
    if (i > -1 && i < (tickets.value.length - 1)) {
        notification.error({ description: '所选座位数小于购票数' });
        return;
    }
    console.log("最终购票：", tickets.value);
    const formatDate = dayjs(dailyTrainTicket.date).format("YYYY-MM-DD");
    // 发起后端的请求,把验证码的信息进行传递到后端进行校验
    request.post("/business/web/confirmOrder/do", {
        dailyTrainTicketId: dailyTrainTicket.id,
        date: formatDate,
        trainCode: dailyTrainTicket.trainCode,
        start: dailyTrainTicket.start,
        end: dailyTrainTicket.end,
        tickets: tickets.value,
        imageCode: imageCode.value,
        imageCodeToken: imageCodeToken.value
    }).then((response) => {
        let data = response.data;
        if (response.data.code === 1) {
            notification.success({ description: "正在下单" });
            imageSecondImageCodeModalVisible.value = false
            console.log("返回的数据为：", response.data.data)
            //进行后端返回的订单的id
            confirmOrder.value = response.data.data;
            //进项查询订单的状态
            queryLineCount();
        } else {
            notification.error({ description: data.message });
        }
        loading.value = false;
        okText.value = '确认';
    });
}
let queryLineCountInterval;
//14、根据订单id查询订单的状态
const queryLineCount = () => {
    confirmOrderLineCount.value = -1;
    //使用定时器进行定时的查询
    queryLineCountInterval = setInterval(function () {
        request.get("/business/web/confirmOrder/queryLineCount/" + confirmOrder.value)
            .then(response => {
                let data = response.data;
                if (data.code === 1) {
                   let result = data.data;
                   switch (result) {
                       case -1:
                           notification.success({ description: "订单成功" });
                           lineModalVisible.value = false;
                           clearInterval(queryLineCountInterval);
                           router.push("/myTicket")
                           break;
                       case -2:
                           notification.error({ description: "订单失败" });
                           lineModalVisible.value = false;
                           clearInterval(queryLineCountInterval);
                           break;
                        case -3:
                            notification.error({ description: "抱歉，没票了！" });
                            lineModalVisible.value = false;
                            clearInterval(queryLineCountInterval);
                            break;   
                        default:
                            confirmOrderLineCount.value = result;    
                            lineModalVisible.value = true
                   }
                }else{
                    notification.error({ description: data.message });
                }
            })
    }, 500);
}
</script>
<style lang="css" scoped>
.order-train-content {
    width: 100%;
    height: 180px;
    background-color: rgb(238, 239, 242);
    border: 1px solid rgb(72, 182, 241);
    border-radius: 8px 8px 0px 0px;
}

.order-passenger-content {
    margin-top: 10px;
    width: 100%;
    height: 640px;
    background-color: rgb(238, 239, 242);
    border: 1px solid rgb(72, 182, 241);
    border-radius: 8px 8px 0px 0px;
}

.order-train-logo {
    width: 100%;
    height: 50px;
    color: rgb(248, 244, 244);
    font-size: 15px;
    padding: 0px 20px;
    line-height: 50px;
    border-radius: 8px 8px 0 0;
    background-color: rgb(32, 142, 227);
}

.order-train-main {
    padding: 10px 10px;
    font-size: 15px;
}

.order-train-text {
    font-size: 18px;
    font-weight: bold;
}

.order-train-Code {
    padding-bottom: 10px;
    border-bottom: 1px dashed gray;
}

.order-train-ticket {
    padding: 10px 0px 10px 0px;
    font-size: 15px;
    font-weight: bold;
}

.order-train-ticket-text {
    color: rgb(232, 123, 73);
}

.order-train-info-text {
    font-size: 14px;
    color: rgb(34, 140, 233);
}

.order-train-passenger {
    border-bottom: 1px dashed gray;
}

.order-train-passenger-content {
    padding: 10px 0px 10px 20px;
}

.order-tickets {
    margin-top: 10px;
}

.order-footer {
    margin-top: 10px;
}

.order-footer p {
    color: rgb(55, 160, 234);
}

.order-submit {
    text-align: center;
}
</style>
