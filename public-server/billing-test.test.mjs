import test from 'node:test';import assert from 'node:assert/strict';import {DatabaseSync} from 'node:sqlite';
import {SKUS,initTestLedger,createTestOrder,testSignature,recordSimulatedCapture,testTier} from './billing-test.mjs';
const now=50000, day=86400000, secret='synthetic-test-secret';
const fixture=()=>{let db=new DatabaseSync(':memory:');initTestLedger(db);return db;};
function evt(id='o1',amount=1500,payment='p1',status='captured',currency='INR'){return JSON.stringify({event:'payment.captured',payload:{payment:{entity:{id:payment,order_id:id,amount,status,currency}}}})}
function capture(db,raw,at=now){return recordSimulatedCapture(db,raw,testSignature(raw,secret),secret,at)}
test('four prices and exact terms',()=>assert.deepEqual(Object.values(SKUS).map(p=>[p.days,p.amount]),[[15,1500],[30,3000],[15,3000],[30,6000]]));
test('basic and pending order no activation',()=>{let db=fixture();assert.equal(testTier(db,'a',now),'basic');assert.equal(createTestOrder(db,'o1','a','plus15').mode,'TEST_ONLY');assert.equal(testTier(db,'a',now),'basic')});
test('capture activates correct account for 15 days then expires',()=>{let db=fixture();createTestOrder(db,'o1','a','plus15');assert.equal(capture(db,evt()).expires,now+15*day);assert.equal(testTier(db,'a',now+15*day-1),'plus');assert.equal(testTier(db,'a',now+15*day),'basic');assert.equal(testTier(db,'b',now),'basic')});
test('pro 30 correct duration',()=>{let db=fixture();createTestOrder(db,'o1','a','pro30');assert.equal(capture(db,evt('o1',6000)).expires,now+30*day);assert.equal(testTier(db,'a',now),'pro')});
test('duplicate capture idempotent',()=>{let db=fixture();createTestOrder(db,'o1','a','plus15');let x=capture(db,evt());let y=capture(db,evt(),now+day);assert.equal(y.duplicate,true);assert.equal(x.expires,y.expires)});
test('tampered amount rejected and transaction rolled back',()=>{let db=fixture();createTestOrder(db,'o1','a','plus15');assert.throws(()=>capture(db,evt('o1',1)),/amount/);assert.equal(testTier(db,'a',now),'basic');assert.equal(capture(db,evt()).duplicate,false)});
test('forged signature rejected',()=>{let db=fixture();createTestOrder(db,'o1','a','plus15');assert.throws(()=>recordSimulatedCapture(db,evt(),'0'.repeat(64),secret,now),/signature/);assert.equal(testTier(db,'a',now),'basic')});
test('authorization not capture and wrong currency rejected',()=>{let db=fixture();createTestOrder(db,'o1','a','plus15');assert.throws(()=>capture(db,evt('o1',1500,'p1','authorized')),/captured/);assert.throws(()=>capture(db,evt('o1',1500,'p1','captured','USD')),/captured/);assert.equal(testTier(db,'a',now),'basic')});
test('unknown sku and order rejected',()=>{let db=fixture();assert.throws(()=>createTestOrder(db,'o1','a','free-pro'));assert.throws(()=>capture(db,evt()),/order/)});
test('one payment cannot activate two orders',()=>{let db=fixture();createTestOrder(db,'o1','a','plus15');createTestOrder(db,'o2','b','plus15');capture(db,evt());assert.throws(()=>capture(db,evt('o2',1500,'p1')));assert.equal(testTier(db,'b',now),'basic')});
