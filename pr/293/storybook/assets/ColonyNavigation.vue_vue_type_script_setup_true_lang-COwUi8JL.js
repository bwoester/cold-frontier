import{h as f,d as D,i as y,n as S,r as _,c as n,b as l,a as r,g as u,u as o,m as g,p as x,q as L,v as j,F as m,f as p,w,l as B,x as M,y as N,z as F,o as a,t as C,A as I}from"./iframe-Ds-8lmda.js";import{S as K}from"./snowflake-BZHkNPjI.js";/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const $={name:"log-out",size:24,node:[["path",{d:"m16 17 5-5-5-5",key:"1bji2h"}],["path",{d:"M21 12H9",key:"dn1m92"}],["path",{d:"M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4",key:"1uf3rs"}]]},A=f($);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const H={name:"menu",size:24,node:[["path",{d:"M4 5h16",key:"1tepv9"}],["path",{d:"M4 12h16",key:"1lakjw"}],["path",{d:"M4 19h16",key:"1djgab"}]]},R=f(H);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const q={name:"x",size:24,node:[["path",{d:"M18 6 6 18",key:"1bl5f8"}],["path",{d:"m6 6 12 12",key:"d8bk6v"}]]},E=f(q),G={class:"flex items-center justify-between gap-2 px-1 py-2"},O={class:"flex items-center gap-2 text-sm font-bold tracking-widest uppercase"},T=["aria-controls","aria-expanded"],U=["id"],X={"aria-label":"Spiel"},J=["aria-label"],W=D({__name:"ColonyNavigation",props:{modelValue:{default:y[0]},modelModifiers:{}},emits:["update:modelValue"],setup(z){const h=S(z,"modelValue"),b=F(),k=_(),s=_(!1);function d(){var c;s.value&&(s.value=!1,(c=k.value)==null||c.focus())}return(c,t)=>{const v=B("RouterLink");return a(),n("aside",{class:"border-line bg-night/80 p-2 md:w-56 md:shrink-0 md:border-r",onKeydown:N(d,["esc"])},[l("header",G,[l("div",O,[r(o(K),{class:"text-ice","aria-hidden":"true"}),t[2]||(t[2]=u("Cold Frontier "))]),l("button",{ref_key:"toggle",ref:k,type:"button",class:"grid size-10 cursor-pointer place-items-center md:hidden","aria-label":"Spielmenü","aria-controls":o(b),"aria-expanded":s.value,onClick:t[0]||(t[0]=e=>s.value=!s.value)},[(a(),g(x(s.value?o(E):o(R)),{"aria-hidden":"true"}))],8,T)]),l("div",{id:o(b),class:M({"hidden md:block":!s.value})},[L(l("select",{"onUpdate:modelValue":t[1]||(t[1]=e=>h.value=e),"aria-label":"Kolonie",class:"game-field my-2 w-full"},[(a(!0),n(m,null,p(o(y),e=>(a(),n("option",{key:e},C(e),1))),128))],512),[[j,h.value]]),l("nav",X,[(a(!0),n(m,null,p(o(I),(e,V)=>(a(),n("ul",{key:e.label,"aria-label":e.label,class:"my-2 border-t border-line pt-2"},[(a(!0),n(m,null,p(e.links,i=>(a(),n("li",{key:i.path},[r(v,{to:i.path,class:M(["game-link",{"flex-row-reverse":V%2===1}]),onClick:d},{default:w(()=>[(a(),g(x(i.icon),{size:17,"aria-hidden":"true"})),u(" "+C(i.label),1)]),_:2},1032,["to","class"])]))),128))],8,J))),128)),r(v,{to:"/logout",class:"game-link border-t border-line text-muted",onClick:d},{default:w(()=>[r(o(A),{size:17,"aria-hidden":"true"}),t[3]||(t[3]=u("Abmelden "))]),_:1})])],10,U)],32)}}});export{W as _};
