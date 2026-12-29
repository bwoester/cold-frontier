import{H as e}from"./HoloCard-BTaYGCSB.js";import{S as r}from"./StarsBackground-BtyRO_L7.js";import"./iframe-C6MMcwXC.js";import"./preload-helper-Dp1pzeXC.js";import"./_plugin-vue_export-helper-DlAUqK2U.js";const c={title:"Kolonie/HoloCard",component:e,args:{title:"Frosthafen",accent:"all"},argTypes:{accent:{control:"select",options:["all","none","top","bottom","left","right"]}},render:t=>({components:{HoloCard:e,StarsBackground:r},setup:()=>({args:t}),template:`
      <main class="relative isolate grid min-h-screen place-items-center p-4">
        <StarsBackground />
        <div class="w-full max-w-md">
          <HoloCard v-bind="args">
            <div class="flex justify-between gap-4">
              <span>Wasservorrat</span>
              <strong class="tabular-nums">360</strong>
            </div>
            <details class="mt-4 border-t border-cyan-300/20 pt-3">
              <summary class="cursor-pointer text-cyan-200">Versorgung prüfen</summary>
              <p class="mt-3">Zufluss 40/h · Verbrauch 100/h</p>
              <p class="text-amber-300">Bei gleichbleibendem Verbrauch und Zufluss reicht der Vorrat noch 6 Stunden.</p>
            </details>
          </HoloCard>
        </div>
      </main>`})},i={},m={args:{accent:"none"}},p={args:{title:""}},d=["Frosthafen","OhneEckakzente","OhneTitel"];export{i as Frosthafen,m as OhneEckakzente,p as OhneTitel,d as __namedExportsOrder,c as default};
