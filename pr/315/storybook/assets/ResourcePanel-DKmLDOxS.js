import{c as n,d as i,a as c,n as p,t as o,o as e,F as m,i as _,e as t,h as u,v as g,g as h}from"./iframe-XxZyYKys.js";import{S as y}from"./snowflake-CvAXivkk.js";import{_ as f}from"./_plugin-vue_export-helper-DlAUqK2U.js";/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const k={name:"droplet",size:24,node:[["path",{d:"M12 22a7 7 0 0 0 7-7c0-2-1-3.9-3-5.5s-3.5-4-4-6.5c-.5 2.5-2 4.9-4 6.5S5 13 5 15a7 7 0 0 0 7 7",key:"jbeoh6"}]]},x=n(k);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const z={name:"gem",size:24,node:[["path",{d:"M10.5 3 8 9l4 13 4-13-2.5-6",key:"b3dvk1"}],["path",{d:"M17 3a2 2 0 0 1 1.6.8l3 4a2 2 0 0 1 .013 2.382l-7.99 10.986a2 2 0 0 1-3.247 0l-7.99-10.986A2 2 0 0 1 2.4 7.8l2.998-3.997A2 2 0 0 1 7 3z",key:"7w4byz"}],["path",{d:"M2 9h20",key:"16fsjt"}]]},b=n(z);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const v={name:"mountain",size:24,node:[["path",{d:"M9.895 2.553a1 1 0 0 0-1.777-.021l-.061.135-6 17A1 1 0 0 0 3 21h18a1 1 0 0 0 .942-1.336l-5-14a1 1 0 0 0-1.717-.296l-1.208 1.993a1 1 0 0 1-1.752-.067z",key:"3a79ad"}]]},D=n(v),N={water:{name:"Wasser",stock:360,production:-60,capacity:1200,icon:x},ice:{name:"Eis",stock:4820,production:120,capacity:8e3,icon:y},iron:{name:"Eisen",stock:1240,production:80,capacity:3e3,icon:D},silicon:{name:"Silizium",stock:790,production:15,capacity:1500,icon:b}},w=i({__name:"ProductionRate",props:{rate:{}},setup(r){return(s,l)=>(e(),c("span",{class:p(s.rate<0?"text-warning":s.rate>0?"text-accent":"text-muted")},o(s.rate>0?"+":"")+o(s.rate)+"/h",3))}}),S={"aria-label":"Ressourcen",class:"grid grid-cols-2 gap-x-inset gap-y-tight sm:gap-y-inset lg:grid-cols-4"},M={class:"cf-label sm:col-start-2"},E={class:"hidden text-accent sm:col-start-1 sm:row-span-3 sm:row-start-1 sm:block","aria-hidden":"true"},R={class:"contents"},B={class:"col-span-2 sm:col-start-2"},L={class:"cf-quantity"},A={class:"cf-figure text-muted"},C={class:"col-span-2 sm:col-start-2"},P=["aria-label","value","max"],$=i({__name:"ResourcePanel",props:{resources:{}},setup(r){return(s,l)=>(e(),c("dl",S,[(e(!0),c(m,null,_(s.resources,(a,d)=>(e(),c("div",{key:d,class:"@container relative grid grid-cols-[1fr_auto] items-center gap-x-1 gap-y-0.5 sm:grid-cols-[auto_1fr_auto] sm:gap-x-tight sm:gap-y-1"},[t("dt",M,o(a.name),1),t("dd",E,[(e(),u(g(a.icon),{size:26}))]),t("dd",R,[t("span",B,[t("strong",L,o(a.stock.toLocaleString("de-DE")),1),t("span",A," / "+o(a.capacity.toLocaleString("de-DE")),1)]),h(w,{rate:a.production,class:"cf-figure -col-start-2 row-start-1 text-right"},null,8,["rate"])]),t("dd",C,[t("progress",{class:"game-meter","aria-label":a.name,value:a.stock,max:a.capacity},null,8,P)])]))),128))]))}}),V=f($,[["__scopeId","data-v-5d8a18e0"]]);export{V as R,w as _,N as r};
