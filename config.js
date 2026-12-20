// Configuration de la borne d'accueil du cabinet de Marolles
window.BORNE = {
  SUPABASE_URL: "https://ncquvpcfwtdiuhjsfwpa.supabase.co",
  // Clé publique (sans danger : la base n'autorise que les fonctions prévues, et la liste exige le code accueil)
  SUPABASE_KEY: "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im5jcXV2cGNmd3RkaXVoanNmd3BhIiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTc0NDczNDUsImV4cCI6MjExMzAyMzM0NX0.0PTF6G1ZJ5zor2ymSzx62o5E3CLrqm7yRpvZYv-WSJ0",
  PRATICIENS: [
    {id:"BS",  nom:"Dr Benjamin Serror", c:"#1f6f6b"},
    {id:"SS",  nom:"Dr Sarah Serror",    c:"#a2577c"},
    {id:"DAS", nom:"Dr Dan Serror",      c:"#3b6ea5"},
    {id:"ZNC", nom:"Dr Naït Chabane",    c:"#b07a1c"},
    {id:"NSP", nom:"Je ne sais pas",     c:"#93b9c8"},
  ],
};

window.rpc = async function(fn, args){
  const r = await fetch(BORNE.SUPABASE_URL + "/rest/v1/rpc/" + fn, {
    method: "POST",
    headers: {
      "apikey": BORNE.SUPABASE_KEY,
      "Authorization": "Bearer " + BORNE.SUPABASE_KEY,
      "Content-Type": "application/json",
    },
    body: JSON.stringify(args || {}),
  });
  if (!r.ok) { const t = await r.text().catch(()=>""); throw new Error(t || ("HTTP " + r.status)); }
  const txt = await r.text();
  return txt ? JSON.parse(txt) : null;
};
window.esc = v => String(v ?? "").replace(/[&<>"']/g, ch => ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[ch]));

if ("serviceWorker" in navigator) {
  window.addEventListener("load", () => navigator.serviceWorker.register("sw.js").catch(()=>{}));
}
