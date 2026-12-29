import{z as f,d as D,c as v,A as S,r as _,e as n,f as l,b as r,h as u,n as o,a as g,B as x,C as B,D as L,F as m,p,w,y as j,q as C,E as N,G as F,o as a,t as M,H}from"./iframe-DPBYO1T4.js";import{S as I}from"./snowflake-BFuHMpxp.js";/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const K={name:"log-out",size:24,node:[["path",{d:"m16 17 5-5-5-5",key:"1bji2h"}],["path",{d:"M21 12H9",key:"dn1m92"}],["path",{d:"M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4",key:"1uf3rs"}]]},$=f(K);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const A={name:"menu",size:24,node:[["path",{d:"M4 5h16",key:"1tepv9"}],["path",{d:"M4 12h16",key:"1lakjw"}],["path",{d:"M4 19h16",key:"1djgab"}]]},E=f(A);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const G={name:"x",size:24,node:[["path",{d:"M18 6 6 18",key:"1bl5f8"}],["path",{d:"m6 6 12 12",key:"d8bk6v"}]]},R=f(G),q={class:"flex items-center justify-between gap-2 px-1 py-2"},O={class:"flex items-center gap-2 text-sm font-bold tracking-widest uppercase"},T=["aria-controls","aria-expanded"],U=["id"],X={"aria-label":"Spiel"},J=["aria-label"],W=D({__name:"ColonyNavigation",props:{modelValue:{default:v[0]},modelModifiers:{}},emits:["update:modelValue"],setup(z){const h=S(z,"modelValue"),b=F(),k=_(),s=_(!1);function d(){var c;s.value&&(s.value=!1,(c=k.value)==null||c.focus())}return(c,t)=>{const y=j("RouterLink");return a(),n("aside",{class:"border-line bg-night/80 p-2 md:w-56 md:shrink-0 md:border-r",onKeydown:N(d,["esc"])},[l("header",q,[l("div",O,[r(o(I),{class:"text-ice","aria-hidden":"true"}),t[2]||(t[2]=u("Cold Frontier "))]),l("button",{ref_key:"toggle",ref:k,type:"button",class:"grid size-10 cursor-pointer place-items-center md:hidden","aria-label":"Spielmenü","aria-controls":o(b),"aria-expanded":s.value,onClick:t[0]||(t[0]=e=>s.value=!s.value)},[(a(),g(x(s.value?o(R):o(E)),{"aria-hidden":"true"}))],8,T)]),l("div",{id:o(b),class:C({"hidden md:block":!s.value})},[B(l("select",{"onUpdate:modelValue":t[1]||(t[1]=e=>h.value=e),"aria-label":"Kolonie",class:"game-field my-2 w-full"},[(a(!0),n(m,null,p(o(v),e=>(a(),n("option",{key:e},M(e),1))),128))],512),[[L,h.value]]),l("nav",X,[(a(!0),n(m,null,p(o(H),(e,V)=>(a(),n("ul",{key:e.label,"aria-label":e.label,class:"my-2 border-t border-line pt-2"},[(a(!0),n(m,null,p(e.links,i=>(a(),n("li",{key:i.path},[r(y,{to:i.path,class:C(["game-link",{"flex-row-reverse":V%2===1}]),onClick:d},{default:w(()=>[(a(),g(x(i.icon),{size:17,"aria-hidden":"true"})),u(" "+M(i.label),1)]),_:2},1032,["to","class"])]))),128))],8,J))),128)),r(y,{to:"/logout",class:"game-link border-t border-line text-muted",onClick:d},{default:w(()=>[r(o($),{size:17,"aria-hidden":"true"}),t[3]||(t[3]=u("Abmelden "))]),_:1})])],10,U)],32)}}});export{W as _};
