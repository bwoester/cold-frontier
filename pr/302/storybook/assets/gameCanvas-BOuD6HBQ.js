import{S as a}from"./StarsBackground-U5Ppnu4w.js";const r=(t,{parameters:s})=>({components:{StarsBackground:a},setup:()=>({stars:s.starfield!==!1}),template:`
    <main class="relative isolate grid min-h-screen place-items-center p-4">
      <StarsBackground v-if="stars" />
      <div class="w-full min-w-0 max-w-5xl"><story /></div>
    </main>`});export{r as g};
