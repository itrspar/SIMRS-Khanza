(function(){
if(!window.crypto||window.crypto.subtle||!window.kriptoJava)return;
var J=window.kriptoJava;
var HL={'SHA-1':20,'SHA-256':32,'SHA-384':48,'SHA-512':64};
function u8(x){return x instanceof ArrayBuffer?new Uint8Array(x):new Uint8Array(x.buffer,x.byteOffset,x.byteLength);}
function enc(x){var a=u8(x),s='',i;for(i=0;i<a.length;i+=8192)s+=String.fromCharCode.apply(null,a.subarray(i,i+8192));return btoa(s).split('+').join('-').split('/').join('_').replace(/=+$/,'');}
function dec(s){s=s.split('-').join('+').split('_').join('/');while(s.length%4)s+='=';var t=atob(s),a=new Uint8Array(t.length),i;for(i=0;i<t.length;i++)a[i]=t.charCodeAt(i);return a;}
function buf(a){return a.buffer.slice(a.byteOffset,a.byteOffset+a.byteLength);}
function cat(){var n=0,i,o,p=0;for(i=0;i<arguments.length;i++)n+=arguments[i].length;o=new Uint8Array(n);for(i=0;i<arguments.length;i++){o.set(arguments[i],p);p+=arguments[i].length;}return o;}
function nm(a){return typeof a==='string'?a:a.name;}
function hs(h){return (typeof h==='string'?h:h.name).toUpperCase();}
function sz(c){return c==='P-384'?48:32;}
function Kunci(t,a,e,u,o){this.type=t;this.algorithm=a;this.extractable=e;this.usages=u;this._=o;}
function sec(a,e,u,k){var n=nm(a),al={name:n};if(a.hash)al.hash={name:hs(a.hash)};if(n==='HMAC')al.length=a.length||k.length*8;if(n.indexOf('AES')===0)al.length=k.length*8;return new Kunci('secret',al,e,u,{k:k});}
function ec(a,e,u,c,d,x,y){return new Kunci(d?'private':'public',{name:'ECDH',namedCurve:c},e,u,{c:c,d:d,x:x,y:y});}
function hmac(h,k,d){return dec(J.hmac(h,enc(k),enc(d)));}
function hkdf(h,ikm,salt,info,n){var l=HL[h],prk=hmac(h,salt.length?salt:new Uint8Array(l),ikm),t=new Uint8Array(0),o=new Uint8Array(0),i=1;while(o.length<n){t=hmac(h,prk,cat(t,info,new Uint8Array([i++])));o=cat(o,t);}return o.subarray(0,n);}
var S={
async digest(a,d){return buf(dec(J.digest(hs(a),enc(d))));},
async generateKey(a,e,u){var n=nm(a),p;if(n==='ECDH'){p=J.ecGenerate(a.namedCurve).split('.');return{privateKey:ec(a,e,u,a.namedCurve,p[0],p[1],p[2]),publicKey:ec(a,true,[],a.namedCurve,null,p[1],p[2])};}
if(n==='AES-GCM'){p=new Uint8Array(a.length/8);window.crypto.getRandomValues(p);return sec(a,e,u,p);}
throw new Error('NotSupportedError: generateKey '+n);},
async importKey(f,d,a,e,u){var n=nm(a),r,s=sz(a.namedCurve);
if(n==='ECDH'){if(f==='raw'){r=u8(d);if(r.length!==2*s+1||r[0]!==4)throw new Error('DataError: raw EC key');return ec(a,e,u,a.namedCurve,null,enc(r.subarray(1,1+s)),enc(r.subarray(1+s)));}
if(f==='jwk'){if(d.kty!=='EC'||d.crv!==a.namedCurve||!d.x||!d.y)throw new Error('DataError: jwk EC key');return ec(a,e,u,a.namedCurve,d.d||null,d.x,d.y);}
throw new Error('NotSupportedError: importKey '+f+' '+n);}
if(f==='raw')return sec(a,e,u,new Uint8Array(u8(d)));
if(f==='jwk'&&d.kty==='oct')return sec(a,e,u,dec(d.k));
throw new Error('NotSupportedError: importKey '+f+' '+n);},
async exportKey(f,k){var o=k._,r;if(!k.extractable)throw new Error('InvalidAccessError: key not extractable');
if(k.algorithm.name==='ECDH'){if(f==='raw'){if(o.d)throw new Error('InvalidAccessError: private key');return buf(cat(new Uint8Array([4]),dec(o.x),dec(o.y)));}
if(f==='jwk'){r={kty:'EC',crv:o.c,x:o.x,y:o.y,ext:true,key_ops:k.usages};if(o.d)r.d=o.d;return r;}}
else{if(f==='raw')return buf(o.k);if(f==='jwk')return{kty:'oct',k:enc(o.k),ext:true,key_ops:k.usages};}
throw new Error('NotSupportedError: exportKey '+f);},
async deriveBits(a,k,n){var o=k._,r;
if(nm(a)==='ECDH'){r=dec(J.ecdh(o.c,o.d,a.public._.x,a.public._.y));return buf(n?r.subarray(0,n>>3):r);}
if(nm(a)==='HKDF')return buf(hkdf(hs(a.hash),o.k,u8(a.salt),u8(a.info),n>>3));
throw new Error('NotSupportedError: deriveBits '+nm(a));},
async sign(a,k,d){if(nm(a)!=='HMAC')throw new Error('NotSupportedError: sign '+nm(a));return buf(hmac(k.algorithm.hash.name,k._.k,u8(d)));},
async encrypt(a,k,d){return buf(dec(J.gcm(true,enc(k._.k),enc(a.iv),enc(a.additionalData||new Uint8Array(0)),enc(d))));},
async decrypt(a,k,d){return buf(dec(J.gcm(false,enc(k._.k),enc(a.iv),enc(a.additionalData||new Uint8Array(0)),enc(d))));}
};
Object.defineProperty(window.crypto,'subtle',{value:S,configurable:true});
})();
