import{m as n,d as l,a as o,F as r,x as d,o as s,f as t,z as e,k as p,A as m,n as _}from"./iframe-CB8B-Ed5.js";import{S as h}from"./snowflake-CMoNwMUm.js";/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const g={name:"droplet",size:24,node:[["path",{d:"M12 22a7 7 0 0 0 7-7c0-2-1-3.9-3-5.5s-3.5-4-4-6.5c-.5 2.5-2 4.9-4 6.5S5 13 5 15a7 7 0 0 0 7 7",key:"jbeoh6"}]]},u=n(g);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const f={name:"gem",size:24,node:[["path",{d:"M10.5 3 8 9l4 13 4-13-2.5-6",key:"b3dvk1"}],["path",{d:"M17 3a2 2 0 0 1 1.6.8l3 4a2 2 0 0 1 .013 2.382l-7.99 10.986a2 2 0 0 1-3.247 0l-7.99-10.986A2 2 0 0 1 2.4 7.8l2.998-3.997A2 2 0 0 1 7 3z",key:"7w4byz"}],["path",{d:"M2 9h20",key:"16fsjt"}]]},k=n(f);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const y={name:"mountain",size:24,node:[["path",{d:"M9.895 2.553a1 1 0 0 0-1.777-.021l-.061.135-6 17A1 1 0 0 0 3 21h18a1 1 0 0 0 .942-1.336l-5-14a1 1 0 0 0-1.717-.296l-1.208 1.993a1 1 0 0 1-1.752-.067z",key:"3a79ad"}]]},x=n(y),F={water:{name:"Wasser",stock:360,production:"-60/h",capacity:1200,icon:u},ice:{name:"Eis",stock:4820,production:"+120/h",capacity:8e3,icon:h},iron:{name:"Eisen",stock:1240,production:"+80/h",capacity:3e3,icon:x},silicon:{name:"Silizium",stock:790,production:"+15/h",capacity:1500,icon:k}},b={"aria-label":"Ressourcen",class:"grid grid-cols-2 gap-tight xl:grid-cols-4"},z={class:"cf-label sm:col-start-2"},w={class:"hidden text-accent sm:col-start-1 sm:row-span-3 sm:row-start-1 sm:block","aria-hidden":"true"},D={key:0},S={class:"flex flex-wrap items-baseline justify-between gap-x-tight @max-[8.25rem]:flex-col sm:col-start-2"},M={class:"cf-quantity"},v={class:"cf-figure text-muted"},E={class:"sm:col-start-2"},A=["aria-label","value","max"],R=l({__name:"ResourcePanel",props:{resources:{}},setup(B){return(c,L)=>(s(),o("dl",b,[(s(!0),o(r,null,d(c.resources,(a,i)=>(s(),o("div",{key:i,class:"cf-inset @container grid items-center gap-x-tight gap-y-1 p-tight sm:grid-cols-[auto_1fr] sm:p-panel"},[t("dt",z,e(a.name),1),t("dd",w,[typeof a.icon=="string"?(s(),o("span",D,e(a.icon),1)):(s(),p(m(a.icon),{key:1,size:26}))]),t("dd",S,[t("span",null,[t("strong",M,e(a.stock.toLocaleString("de-DE")),1),t("span",v," / "+e(a.capacity.toLocaleString("de-DE")),1)]),t("span",{class:_(["cf-figure",a.production.startsWith("-")?"text-warning":"text-gain"])},e(a.production),3)]),t("dd",E,[t("progress",{class:"game-meter","aria-label":a.name,value:a.stock,max:a.capacity},null,8,A)])]))),128))]))}});export{R as _,F as r};
