import{H as e}from"./HoloCard-Br-QNZDx.js";import{g as a}from"./gameCanvas-Cx0yQy7p.js";import"./iframe-DXQJri0K.js";import"./preload-helper-Dp1pzeXC.js";import"./_plugin-vue_export-helper-DlAUqK2U.js";import"./StarsBackground-DknLEGwP.js";const i={title:"Kolonie/HoloCard",component:e,decorators:[a],args:{title:"Frosthafen",accent:"all"},argTypes:{accent:{control:"select",options:["all","none","top","bottom","left","right"]}},render:t=>({components:{HoloCard:e},setup:()=>({args:t}),template:`
      <div class="mx-auto max-w-md">
          <HoloCard v-bind="args">
            <div class="flex justify-between gap-4">
              <span>Wasservorrat</span>
              <strong class="tabular-nums">360</strong>
            </div>
            <details class="mt-4 border-t border-line pt-3">
              <summary class="cf-link">Versorgung prüfen</summary>
              <p class="mt-3">Zufluss 40/h · Verbrauch 100/h</p>
              <p class="text-warning">Bei gleichbleibendem Verbrauch und Zufluss reicht der Vorrat noch 6 Stunden.</p>
            </details>
          </HoloCard>
      </div>`})},m={},p={parameters:{starfield:!1}},d={args:{accent:"none"}},u={args:{title:""}},f=["Frosthafen","Neutral","OhneEckakzente","OhneTitel"];export{m as Frosthafen,p as Neutral,d as OhneEckakzente,u as OhneTitel,f as __namedExportsOrder,i as default};
