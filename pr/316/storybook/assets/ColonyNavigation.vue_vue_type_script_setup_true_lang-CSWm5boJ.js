import{c as f,d as D,g as y,D as S,r as _,a as n,e as l,f as r,n as u,u as o,h as g,v as x,E as L,G as j,F as m,i as p,w,C as B,q as C,H as I,I as N,o as a,t as M,J as F}from"./iframe-DTU4icsk.js";import{S as H}from"./snowflake-CeScqzfB.js";/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const K={name:"log-out",size:24,node:[["path",{d:"m16 17 5-5-5-5",key:"1bji2h"}],["path",{d:"M21 12H9",key:"dn1m92"}],["path",{d:"M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4",key:"1uf3rs"}]]},$=f(K);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const E={name:"menu",size:24,node:[["path",{d:"M4 5h16",key:"1tepv9"}],["path",{d:"M4 12h16",key:"1lakjw"}],["path",{d:"M4 19h16",key:"1djgab"}]]},G=f(E);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const R={name:"x",size:24,node:[["path",{d:"M18 6 6 18",key:"1bl5f8"}],["path",{d:"m6 6 12 12",key:"d8bk6v"}]]},q=f(R),A={class:"flex items-center justify-between gap-2 px-1 py-2"},J={class:"flex items-center gap-2 text-sm font-bold tracking-widest uppercase"},O=["aria-controls","aria-expanded"],T=["id"],U={"aria-label":"Spiel"},X=["aria-label"],W=D({__name:"ColonyNavigation",props:{modelValue:{default:y[0]},modelModifiers:{}},emits:["update:modelValue"],setup(V){const h=S(V,"modelValue"),k=N(),b=_(),s=_(!1);function d(){var c;s.value&&(s.value=!1,(c=b.value)==null||c.focus())}return(c,t)=>{const v=B("RouterLink");return a(),n("aside",{class:"border-line bg-night/80 p-2 md:w-56 md:shrink-0 md:border-r",onKeydown:I(d,["esc"])},[l("header",A,[l("div",J,[r(o(H),{class:"text-ice","aria-hidden":"true"}),t[2]||(t[2]=u("Cold Frontier "))]),l("button",{ref_key:"toggle",ref:b,type:"button",class:"grid size-10 cursor-pointer place-items-center md:hidden","aria-label":"Spielmenü","aria-controls":o(k),"aria-expanded":s.value,onClick:t[0]||(t[0]=e=>s.value=!s.value)},[(a(),g(x(s.value?o(q):o(G)),{"aria-hidden":"true"}))],8,O)]),l("div",{id:o(k),class:C({"hidden md:block":!s.value})},[L(l("select",{"onUpdate:modelValue":t[1]||(t[1]=e=>h.value=e),"aria-label":"Kolonie",class:"game-field my-2 w-full"},[(a(!0),n(m,null,p(o(y),e=>(a(),n("option",{key:e},M(e),1))),128))],512),[[j,h.value]]),l("nav",U,[(a(!0),n(m,null,p(o(F),(e,z)=>(a(),n("ul",{key:e.label,"aria-label":e.label,class:"my-2 border-t border-line pt-2"},[(a(!0),n(m,null,p(e.links,i=>(a(),n("li",{key:i.path},[r(v,{to:i.path,class:C(["game-link",{"flex-row-reverse":z%2===1}]),onClick:d},{default:w(()=>[(a(),g(x(i.icon),{size:17,"aria-hidden":"true"})),u(" "+M(i.label),1)]),_:2},1032,["to","class"])]))),128))],8,X))),128)),r(v,{to:"/logout",class:"game-link border-t border-line text-muted",onClick:d},{default:w(()=>[r(o($),{size:17,"aria-hidden":"true"}),t[3]||(t[3]=u("Abmelden "))]),_:1})])],10,T)],32)}}});export{W as _};
