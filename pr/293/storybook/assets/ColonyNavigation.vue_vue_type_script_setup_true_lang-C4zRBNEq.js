import{y as J,z as I,d as Q,r as j,l as ee,A as te,B as ne,c as m,b as k,e as F,h as S,w as _,i as $,n as M,C as oe,o as d,a as A,g as D,u as v,q as ae,v as se,F as N,f as L,t as V,k as ie,D as re}from"./iframe-DVnhE9ON.js";import{H as le}from"./HoloCard-BV3ttbU9.js";/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const P=t=>/^[a-z0-9]+(?:-[a-z0-9]+)*$/.test(t)?t:(t.match(/\d+[xX]\d+|[A-Z]?[a-z]+|[A-Z]|\d+/g)??[]).join("-").toLowerCase();/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */function ce(t,e,i=[]){if(e==null)throw new Error("[lucide]: iconNode is required when icon name is used");return{name:P(t),size:24,node:e,...i.length>0?{aliases:i}:{}}}/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const x={xmlns:"http://www.w3.org/2000/svg",width:24,height:24,viewBox:"0 0 24 24",fill:"none",stroke:"currentColor","stroke-width":2,"stroke-linecap":"round","stroke-linejoin":"round"};/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const E=(...t)=>{const e=new Set;for(const i of t)if(typeof i=="string")for(const o of i.split(/\s+/))o&&e.add(o);return[...e].join(" ")};/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */function B(t){return t!=null}function de(t,e={}){var u,r;const i=e.attributeNames??{},o=a=>i[a]??a,h=t.size??t.width??x.width,p=t.size??t.height??x.height,w=((u=t.aliases)==null?void 0:u.filter(a=>typeof a=="string"&&a.trim()!=="").map(a=>`lucide-${a}`))??[],f=[...t.name?[`lucide-${t.name}`]:[],...w],g=((r=e.className)==null?void 0:r.split(" ").filter(Boolean))??[],b=e.includeDefaultClasses===!1?E(...g):E("lucide",...f,...g);let n=e.strokeWidth??x["stroke-width"];if(e.absoluteStrokeWidth){const a=Number(n)*Number(t.size??t.width??x.width)/Number(e.size??e.width??x.width);Number.isFinite(a)&&(n=a)}return["svg",{...Object.entries(x).reduce((a,[c,y])=>(a[o(c)]=y,a),{}),..."color"in e&&e.color&&{[o("stroke")]:e.color},..."size"in e&&B(e.size)&&{[o("width")]:e.size,[o("height")]:e.size},..."width"in e&&B(e.width)&&{[o("width")]:e.width},..."height"in e&&B(e.height)&&{[o("height")]:e.height},[o("stroke-width")]:n,...b&&{[o("class")]:b},[o("viewBox")]:`0 0 ${h} ${p}`,...e.hasA11yProp===!1?{[o("aria-hidden")]:"true"}:{},..."attributes"in e&&e.attributes},t.node.map(a=>{const[c,y,z]=a,C=e.nonScalingStroke?{[o("vector-effect")]:"non-scaling-stroke",...y}:y;return z?[c,C,z]:[c,C]})]}/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const ue=t=>{if(t==null||typeof t!="object")return!1;for(const e in t)if(Object.prototype.hasOwnProperty.call(t,e)&&(e.startsWith("aria-")||e==="role"||e==="title")&&t[e]!=null)return!0;return!1};/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const he=t=>t==="";/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const ye=Symbol("lucide-icons");function me(){return J(ye,{})}/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const H=(...t)=>{const e=t.find(i=>i!=null);return he(e)||e===!0},ke=({name:t,iconNode:e,"icon-node":i,icon:o={name:t&&P(t),node:e??i??[],size:24,aliases:[]},absoluteStrokeWidth:h,"absolute-stroke-width":p,nonScalingStroke:w,"non-scaling-stroke":f,strokeWidth:g,"stroke-width":b,size:n,width:s=n,height:u=n,color:r,...a},{slots:c})=>{var W;const{size:y,color:z,strokeWidth:C=2,absoluteStrokeWidth:R=!1,nonScalingStroke:T=!1,class:q=""}=me(),O=H(h,p,R),U=H(w,f,T);delete a.class;const G=(W=c.default)==null?void 0:W.call(c),[,X,K=[]]=de(o,{color:r??z,width:s??n??y,height:u??n??y,strokeWidth:g??b??C,absoluteStrokeWidth:O,nonScalingStroke:U,className:q,hasA11yProp:ue(a),attributes:a});return I("svg",X,[...K.map(([Z,Y])=>I(Z,Y)),...G??[]])};/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */function l(t,e=[]){const i=typeof t=="string"?ce(t,e):t;return(o,{slots:h})=>I(ke,{...o,icon:i},h.default?{default:h.default}:void 0)}/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const pe={name:"arrow-left-right",size:24,node:[["path",{d:"M8 3 4 7l4 4",key:"9rb6wj"}],["path",{d:"M4 7h16",key:"6tx8e3"}],["path",{d:"m16 21 4-4-4-4",key:"siv7j2"}],["path",{d:"M20 17H4",key:"h6l3hr"}]]},fe=l(pe);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const ge={name:"chart-column",size:24,node:[["path",{d:"M3 3v16a2 2 0 0 0 2 2h16",key:"c24i48"}],["path",{d:"M18 17V9",key:"2bz60n"}],["path",{d:"M13 17V5",key:"1frdt8"}],["path",{d:"M8 17v-3",key:"17ska0"}]],aliases:["bar-chart-3"]},be=l(ge);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const ve={name:"crosshair",size:24,node:[["circle",{cx:"12",cy:"12",r:"10",key:"1mglay"}],["line",{x1:"22",x2:"18",y1:"12",y2:"12",key:"l9bcsi"}],["line",{x1:"6",x2:"2",y1:"12",y2:"12",key:"13hhkx"}],["line",{x1:"12",x2:"12",y1:"6",y2:"2",key:"10w3f3"}],["line",{x1:"12",x2:"12",y1:"22",y2:"18",key:"15g9kq"}]]},xe=l(ve);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const we={name:"factory",size:24,node:[["path",{d:"M12 16h.01",key:"1drbdi"}],["path",{d:"M16 16h.01",key:"1f9h7w"}],["path",{d:"M3 19a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V8.5a.5.5 0 0 0-.769-.422l-4.462 2.844A.5.5 0 0 1 15 10.5v-2a.5.5 0 0 0-.769-.422L9.77 10.922A.5.5 0 0 1 9 10.5V5a2 2 0 0 0-2-2H5a2 2 0 0 0-2 2z",key:"1iv0i2"}],["path",{d:"M8 16h.01",key:"18s6g9"}]]},Me=l(we);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const ze={name:"flask-conical",size:24,node:[["path",{d:"M14 2v6a2 2 0 0 0 .245.96l5.51 10.08A2 2 0 0 1 18 22H6a2 2 0 0 1-1.755-2.96l5.51-10.08A2 2 0 0 0 10 8V2",key:"18mbvz"}],["path",{d:"M6.453 15h11.094",key:"3shlmq"}],["path",{d:"M8.5 2h7",key:"csnxdl"}]]},Ce=l(ze);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const Se={name:"house",size:24,node:[["path",{d:"M15 21v-8a1 1 0 0 0-1-1h-4a1 1 0 0 0-1 1v8",key:"5wwlr5"}],["path",{d:"M3 10a2 2 0 0 1 .709-1.528l7-6a2 2 0 0 1 2.582 0l7 6A2 2 0 0 1 21 10v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z",key:"r6nss1"}]],aliases:["home"]},_e=l(Se);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const $e={name:"log-out",size:24,node:[["path",{d:"m16 17 5-5-5-5",key:"1bji2h"}],["path",{d:"M21 12H9",key:"dn1m92"}],["path",{d:"M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4",key:"1uf3rs"}]]},Ae=l($e);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const De={name:"mail",size:24,node:[["path",{d:"m22 7-8.991 5.727a2 2 0 0 1-2.009 0L2 7",key:"132q7q"}],["rect",{x:"2",y:"4",width:"20",height:"16",rx:"2",key:"izxlao"}]]},Ne=l(De);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const Le={name:"menu",size:24,node:[["path",{d:"M4 5h16",key:"1tepv9"}],["path",{d:"M4 12h16",key:"1lakjw"}],["path",{d:"M4 19h16",key:"1djgab"}]]},Be=l(Le);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const Ie={name:"orbit",size:24,node:[["path",{d:"M20.341 6.484A10 10 0 0 1 10.266 21.85",key:"1enhxb"}],["path",{d:"M3.659 17.516A10 10 0 0 1 13.74 2.152",key:"1crzgf"}],["circle",{cx:"12",cy:"12",r:"3",key:"1v7zrd"}],["circle",{cx:"19",cy:"5",r:"2",key:"mhkx31"}],["circle",{cx:"5",cy:"19",r:"2",key:"v8kfzx"}]]},We=l(Ie);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const je={name:"rocket",size:24,node:[["path",{d:"M12 15v5s3.03-.55 4-2c1.08-1.62 0-5 0-5",key:"qeys4"}],["path",{d:"M4.5 16.5c-1.5 1.26-2 5-2 5s3.74-.5 5-2c.71-.84.7-2.13-.09-2.91a2.18 2.18 0 0 0-2.91-.09",key:"u4xsad"}],["path",{d:"M9 12a22 22 0 0 1 2-3.95A12.88 12.88 0 0 1 22 2c0 2.72-.78 7.5-6 11a22.4 22.4 0 0 1-4 2z",key:"676m9"}],["path",{d:"M9 12H4s.55-3.03 2-4c1.62-1.08 5 .05 5 .05",key:"92ym6u"}]]},Fe=l(je);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const Ve={name:"send",size:24,node:[["path",{d:"M10.03 15.76a3 3 0 0 0-1.8-1.8l-5.71-2.08a1 1 0 0 1 .1-1.8l17-7a1 1 0 0 1 1.3 1.3l-7 17a1 1 0 0 1-1.86-.04z",key:"16rpl6"}],["path",{d:"M20.7 3.3 9.34 14.66",key:"zlf921"}]]},Ee=l(Ve);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const He={name:"shield",size:24,node:[["path",{d:"M20 13c0 5-3.5 7.5-7.66 8.95a1 1 0 0 1-.67-.01C7.5 20.5 4 18 4 13V6a1 1 0 0 1 1-1c2 0 4.5-1.2 6.24-2.72a1.17 1.17 0 0 1 1.52 0C14.51 3.81 17 5 19 5a1 1 0 0 1 1 1z",key:"oel41y"}]]},Pe=l(He);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const Re={name:"snowflake",size:24,node:[["path",{d:"m10 20-1.25-2.5L6 18",key:"18frcb"}],["path",{d:"M10 4 8.75 6.5 6 6",key:"7mghy3"}],["path",{d:"m14 20 1.25-2.5L18 18",key:"1chtki"}],["path",{d:"m14 4 1.25 2.5L18 6",key:"1b4wsy"}],["path",{d:"m17 21-3-6h-4",key:"15hhxa"}],["path",{d:"m17 3-3 6 1.5 3",key:"11697g"}],["path",{d:"M2 12h6.5L10 9",key:"kv9z4n"}],["path",{d:"m20 10-1.5 2 1.5 2",key:"1swlpi"}],["path",{d:"M22 12h-6.5L14 15",key:"1mxi28"}],["path",{d:"m4 10 1.5 2L4 14",key:"k9enpj"}],["path",{d:"m7 21 3-6-1.5-3",key:"j8hb9u"}],["path",{d:"m7 3 3 6h4",key:"1otusx"}]]},Te=l(Re);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const qe={name:"user",size:24,node:[["path",{d:"M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2",key:"975kel"}],["circle",{cx:"12",cy:"7",r:"4",key:"17ys0d"}]]},Oe=l(qe);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const Ue={name:"users",size:24,node:[["path",{d:"M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2",key:"1yyitq"}],["path",{d:"M16 3.128a4 4 0 0 1 0 7.744",key:"16gr8j"}],["path",{d:"M22 21v-2a4 4 0 0 0-3-3.87",key:"kshegd"}],["circle",{cx:"9",cy:"7",r:"4",key:"nufk8"}]]},Ge=l(Ue);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const Xe={name:"x",size:24,node:[["path",{d:"M18 6 6 18",key:"1bl5f8"}],["path",{d:"m6 6 12 12",key:"d8bk6v"}]]},Ke=l(Xe),Ze=[{id:1,name:"Borealis VI",type:"Ice Planet"},{id:2,name:"Ignis Prime",type:"Volcanic Moon"},{id:3,name:"Verdant Echo",type:"Forest World"}],Ye=[{title:"OPERATIONS",icon:"🔧",alignment:"left",links:[{icon:"🪐",text:"Overview",route:"/game",description:"Planet status dashboard"},{icon:"🏗️",text:"Buildings",route:"/game/buildings",description:"Construct and upgrade planetary facilities"},{icon:"🔬",text:"Research",route:"/game/research",description:"Develop new technologies"},{icon:"💱",text:"Trade",route:"/game/trade",description:"Trade resources with other players"},{icon:"📊",text:"Economy",route:"/game/economy",description:"Economic overview and forecasts"}]},{title:"MILITARY",icon:"⚔️",alignment:"right",links:[{icon:"🚀",text:"Shipyard",route:"/game/shipyard",description:"Build and manage your fleet"},{icon:"🛡️",text:"Defense",route:"/game/defense",description:"Construct planetary defenses"},{icon:"⚔️",text:"Fleet",route:"/game/fleet",description:"Fleet management and deployment"},{icon:"🎲",text:"Simulator",route:"/game/simulator",description:"Battle simulator"}]},{title:"INTELLIGENCE",icon:"🌌",alignment:"left",links:[{icon:"🌌",text:"Universe",route:"/game/universe",description:"Explore the galactic map"},{icon:"✉️",text:"Messages",route:"/game/messages",description:"Communication center"},{icon:"👤",text:"Profile",route:"/game/profile",description:"Commander profile and settings"},{icon:"🤝",text:"Alliance",route:"/game/alliance",description:"Alliance management"}]}],Je={class:"flex items-center justify-between gap-2 px-1 py-2"},Qe={class:"flex items-center gap-2 text-sm font-bold tracking-widest uppercase"},et=["aria-expanded"],tt={"aria-label":"Spiel"},nt={key:0,class:"min-w-0 flex-1 p-3 lg:p-5"},st=Q({__name:"ColonyNavigation",props:{variant:{},alternating:{type:Boolean}},setup(t){const e=["Frosthafen",...Ze.slice(1).map(n=>n.name)],i=j(e[0]),o=j(!1),h=te(),p=re();ee(()=>h.replace("/game"));const w={Overview:["Übersicht",_e],Buildings:["Gebäude",Me],Research:["Forschung",Ce],Trade:["Handel",fe],Economy:["Wirtschaft",be],Shipyard:["Schiffbau",Fe],Defense:["Verteidigung",Pe],Fleet:["Flotten",Ee],Simulator:["Simulator",xe],Universe:["Universum",We],Messages:["Nachrichten",Ne],Profile:["Profil",Oe],Alliance:["Allianzen",Ge]},f=Ye.map(n=>({right:n.alignment==="right",links:n.links.map(s=>{const[u,r]=w[s.text];return{label:u,icon:r,route:s.route}})})),g=f.flatMap(n=>n.links),b=ne(()=>{var n;return((n=g.find(s=>s.route===p.path))==null?void 0:n.label)??"Abmelden"});return(n,s)=>{const u=ie("RouterLink");return d(),m("div",{class:M(n.$slots.default?"w-full md:flex":"w-60 max-w-full")},[k("aside",{class:M(["shrink-0",[n.$slots.default&&"md:w-56",n.variant==="Cold Frontier"?"border-cyan-300/25 bg-slate-950/60 p-2 md:border-r":"p-2"]])},[(d(),S($(n.variant==="IceWars Modern"?le:"div"),null,{default:_(()=>[k("header",Je,[k("div",Qe,[A(v(Te),{class:"text-cyan-300"}),s[4]||(s[4]=D("Cold Frontier "))]),n.$slots.default?(d(),m("button",{key:0,class:"p-1 md:hidden","aria-label":"Spielmenü","aria-expanded":o.value,onClick:s[0]||(s[0]=r=>o.value=!o.value)},[(d(),S($(o.value?v(Ke):v(Be))))],8,et)):F("",!0)]),k("div",{class:M(n.$slots.default&&!o.value&&"hidden md:block")},[ae(k("select",{"onUpdate:modelValue":s[1]||(s[1]=r=>i.value=r),"aria-label":"Kolonie",class:"my-2 w-full rounded-md border border-cyan-300/30 bg-slate-900 p-2 text-sm text-cyan-100"},[(d(),m(N,null,L(e,r=>k("option",{key:r},V(r),1)),64))],512),[[se,i.value]]),k("nav",tt,[(d(!0),m(N,null,L(v(f),(r,a)=>(d(),m("div",{key:a,class:M(["my-2",[n.variant==="IceWars Modern"?"rounded-lg bg-blue-400/5 py-1":"border-t border-cyan-300/20 pt-2",n.variant==="IceWars Modern"&&(n.alternating&&r.right?"ml-3 border-r-2 border-cyan-300/50":"mr-3 border-l-2 border-cyan-300/50")]])},[(d(!0),m(N,null,L(r.links,c=>(d(),S(u,{key:c.route,to:c.route,class:M(["nav-link gap-2.5 px-2 font-medium focus-visible:outline-cyan-200",[v(p).path!==c.route&&"text-slate-100",n.alternating&&r.right&&"flex-row-reverse",n.variant==="Cold Frontier"&&"rounded-none py-2.5"]]),"exact-active-class":"bg-cyan-400/15 text-cyan-200 inset-ring inset-ring-cyan-300/60",onClick:s[2]||(s[2]=y=>o.value=!1)},{default:_(()=>[(d(),S($(c.icon),{size:17,"aria-hidden":"true"})),D(" "+V(c.label),1)]),_:2},1032,["to","class"]))),128))],2))),128)),A(u,{to:"/logout",class:"nav-link gap-2 border-t border-cyan-300/20 text-slate-400",onClick:s[3]||(s[3]=r=>o.value=!1)},{default:_(()=>[A(v(Ae),{size:16}),s[5]||(s[5]=D("Abmelden "))]),_:1})])],2)]),_:1}))],2),n.$slots.default?(d(),m("main",nt,[oe(n.$slots,"default",{colony:i.value,page:b.value})])):F("",!0)],2)}}});export{Te as S,st as _,l as c,Ye as n,Ze as p};
