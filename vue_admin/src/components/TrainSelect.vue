<template>
    <div>
        <a-select v-model:value="trainCode" show-search allowClear :filterOption="filterTrainCodeOption" 
            placeholder="请选择车次" @change="onChange" :style="{width: localWidth}">
            <a-select-option v-for="item in trains" :key="item.code" :value="item.code"
                :label="item.code + item.start + item.end">
                {{ item.code }} | {{ item.start }} ~ {{ item.end }}
            </a-select-option>
        </a-select>
    </div>
</template>
<script lang="js" setup>
import { onMounted, ref,defineProps,defineEmits,watch, computed} from 'vue'    
import request from '@/axios/request'
import { notification } from 'ant-design-vue';
import { isEmpty } from 'lodash';
import { SESSION_ALL_TRAIN, SessionStorage } from '@/utils/sessionStorage';

const trains = ref([]);
const trainCode = ref();

const props = defineProps({
    modelValue: null,
    width: {
        type: String,
        default: "100%"
    }
});
//直接使用计算属性，当宽度发生变化时就直接更新宽度
const localWidth = ref(props.width);

const emit = defineEmits(['update:modelValue'],['change']);

//利用侦听器进行监听父组件的数据的变化，当父组件的数据发生变化时，将数据传递给子组件
watch(()=> props.modelValue,()=>{
    trainCode.value = props.modelValue;
},{immediate:true})

onMounted(() => {
    queryTrainStation();
});   

const onChange = (value) => {
    //整体的逻辑是使用v-model+自定义事件进行数据的传递和更新，当子组件选择的数据变化时，将数据传递给父组件，进行数据的更新
    emit('update:modelValue', value);
    if(trains.value.length > 0){
        let train = trains.value.find(item => item.code === value);
        console.log("选择的车次信息",train);
        emit('change',train)
    }
};

const filterTrainCodeOption = (input, option) => {
    //返回值 true 表示匹配成功，返回 false 表示匹配失败
    return option.label.toLowerCase().indexOf(input.toLowerCase()) >= 0;
};
//查询所有火车车次的信息
const queryTrainStation = () =>{
    let list = SessionStorage.get(SESSION_ALL_TRAIN);
    if(!isEmpty(list)){
        trains.value = list;
        console.log("缓存中的所有车次信息")
    }else{
        request.get("/business/admin/train/query-all").then((response) => {
            let data = response.data;
            if (data.code === 1) {
                trains.value = data.data;
                console.log("所有车次信息",trains.value);
                SessionStorage.set(SESSION_ALL_TRAIN,trains.value);
            } else {
                notification.error({description: data.message});
            }
        });
    }
};

</script>
<style scoped>

</style>
