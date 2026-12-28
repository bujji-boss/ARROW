// Test harness only. Never import this module into the production Worker.
// No payment provider keys, network calls, or real entitlement activation.
import {createHmac,timingSafeEqual} from 'node:crypto';
const DAY=86400000;
export const SKUS=Object.freeze({
  plus15:Object.freeze({tier:'plus',days:15,amount:1500}),
  plus30:Object.freeze({tier:'plus',days:30,amount:3000}),
  pro15:Object.freeze({tier:'pro',days:15,amount:3000}),
  pro30:Object.freeze({tier:'pro',days:30,amount:6000})
});
export function initTestLedger(db) {
  db.exec(`CREATE TABLE demo_orders (id TEXT PRIMARY KEY, account TEXT NOT NULL, sku TEXT NOT NULL, amount INTEGER NOT NULL, state TEXT NOT NULL, expires INTEGER);
  CREATE TABLE demo_payments (id TEXT PRIMARY KEY, order_id TEXT UNIQUE NOT NULL);
  CREATE TABLE demo_access (account TEXT PRIMARY KEY, tier TEXT NOT NULL, expires INTEGER NOT NULL);`);
}
export function createTestOrder(db,id,account,sku) {
  if(!id||!account||!Object.hasOwn(SKUS,sku)) throw Error('Invalid test order');
  const plan=SKUS[sku];
  db.prepare("INSERT INTO demo_orders VALUES(?,?,?,?, 'pending',NULL)").run(id,account,sku,plan.amount);
  return {id,amount:plan.amount,currency:'INR',mode:'TEST_ONLY'};
}
export function testSignature(raw,secret) {return createHmac('sha256',secret).update(raw).digest('hex');}
export function recordSimulatedCapture(db,raw,signature,secret,now) {
  if(!/^[a-f0-9]{64}$/.test(signature||'')||!timingSafeEqual(Buffer.from(signature,'hex'),Buffer.from(testSignature(raw,secret),'hex'))) throw Error('Invalid test signature');
  const e=JSON.parse(raw); const p=e.payload?.payment?.entity;
  if(e.event!=='payment.captured'||!p||p.status!=='captured'||p.currency!=='INR'||!p.id||!p.order_id) throw Error('Not a captured test payment');
  db.exec('BEGIN IMMEDIATE');
  try {
    const order=db.prepare('SELECT * FROM demo_orders WHERE id=?').get(p.order_id);
    if(!order||order.amount!==p.amount) throw Error('Wrong test order or amount');
    if(order.state==='paid') {
      const existing=db.prepare('SELECT * FROM demo_payments WHERE order_id=?').get(order.id);
      if(existing?.id!==p.id) throw Error('Order already paid');
      db.exec('COMMIT');return {duplicate:true,expires:order.expires};
    }
    const plan=SKUS[order.sku];const expires=now+plan.days*DAY;
    db.prepare('INSERT INTO demo_payments VALUES(?,?)').run(p.id,order.id);
    db.prepare("UPDATE demo_orders SET state='paid', expires=? WHERE id=?").run(expires,order.id);
    db.prepare('INSERT OR REPLACE INTO demo_access VALUES(?,?,?)').run(order.account,plan.tier,expires);
    db.exec('COMMIT');return {duplicate:false,expires};
  } catch(e) { db.exec('ROLLBACK');throw e; }
}
export function testTier(db,account,now) {
  const row=db.prepare('SELECT * FROM demo_access WHERE account=?').get(account);
  return row&&row.expires>now?row.tier:'basic';
}
