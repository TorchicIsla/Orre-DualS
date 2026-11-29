/* Sample data for the browser preview only. Not packed into the APK (android/app/build.gradle packs index.html). */
window.XDSample=(()=>{return {in_battle:true,area:'Pyrite Town',sub:'Pyrite Colosseum',
party:[
 {name:'Eevee',g:'m',level:24,hp:61,max_hp:70,exp:.62,status:'',on_field:true,item:'Silk Scarf',types:['Normal'],nature:'Hardy',met:'Outskirt Stand',moves:[['Quick Attack','Normal',28,30],['Bite','Dark',22,25],['Sand-Attack','Ground',15,15],['Tail Whip','Normal',30,30]]},
 {name:'Teddiursa',g:'f',level:20,hp:44,max_hp:52,shadow:true,heart:2,status:'',item:'',types:['Normal'],moves:[['Shadow Rush','Shadow',null,null],['Scratch','Normal',null,null]]},
 {name:'Espeon',g:'f',level:25,hp:18,max_hp:75,exp:.3,status:'psn',item:'Oran Berry',types:['Psychic'],nature:'Modest',met:'Agate Village',moves:[['Confusion','Psychic',20,25],['Quick Attack','Normal',30,30],['Swift','Normal',19,20],['Sand-Attack','Ground',15,15]]},
 {name:'Ledyba',g:'m',level:21,hp:0,max_hp:48,exp:.1,status:'fnt',item:'',types:['Bug','Flying'],moves:[['Tackle','Normal',35,35],['Supersonic','Normal',20,20]]},
 {name:'Spheal',g:'f',level:19,hp:57,max_hp:66,shadow:true,heart:4,status:'',item:'',types:['Ice','Water'],moves:[['Shadow Rush','Shadow',null,null]]}
],
shadows:[['Teddiursa','snag'],['Spheal','snag'],['Shadow 3','seen'],['Shadow 4','']],
items:[['Item 1','Behind the hotel',true],['Item 2','Under the bridge',true],['Item 3','Colosseum lobby, left corner',false],['Item 4','Dock crates',false]],
areas:['Outskirt Stand','Phenac City','Pyrite Town','Pyrite Cave','Agate Village','Mt. Battle'],
tips:[['PURIFYING','Walk with Shadow Pokémon in your party and call to them in battle; each opens the heart a little.'],
 ['HIDDEN ITEMS','Check corners and crates near the Colosseum lobby; items here sit out of the camera’s view.'],
 ['BEFORE YOU LEAVE','Talk to everyone in town again after the Colosseum; some dialogue and items change.']],
dexinfo:{
 1:{name:'Eevee',types:['Normal'],ability:'Run Away',found:'Your starter',stats:[55,55,50,45,65,55],
  evo:[['Eevee',''],['Vaporeon','Water Stone'],['Jolteon','Thunderstone'],['Flareon','Fire Stone'],['Espeon','Sun Shard'],['Umbreon','Moon Shard']],
  moves:[[1,'Tackle','Normal'],[1,'Tail Whip','Normal'],[1,'Helping Hand','Normal'],[8,'Sand-Attack','Ground'],[16,'Growl','Normal'],[23,'Quick Attack','Normal'],[30,'Bite','Dark'],[36,'Baton Pass','Normal'],[42,'Take Down','Normal']]},
 3:{name:'Teddiursa',types:['Normal'],ability:'Pickup',found:'Shadow Pokémon',stats:[60,80,50,50,50,40],
  evo:[['Teddiursa',''],['Ursaring','Lv 30']],
  moves:[[1,'Scratch','Normal'],[1,'Leer','Normal'],[7,'Lick','Ghost'],[13,'Fury Swipes','Normal'],[19,'Fake Tears','Dark'],[25,'Faint Attack','Dark'],[31,'Rest','Psychic'],[37,'Slash','Normal'],[43,'Snore','Normal'],[49,'Thrash','Normal']]}},
memo:Array.from({length:48},(_,i)=>{const n=i+1;const s=[3,7,11,19,22,27,33].includes(n)?'snag':[1,2,5,8,13,16,24,30].includes(n)?'caught':[4,9,14,20,25,31,36].includes(n)?'seen':'';return s?{n,id:n,s,name:n===1?'Eevee':n===3?'Teddiursa':'Pokémon '+n}:null}).filter(Boolean)
};})();
