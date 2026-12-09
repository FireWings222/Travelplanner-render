import {test} from 'node:test';
import assert from 'node:assert/strict';
import {readPlans, getPlan, savePlan, deletePlan} from '../../main/resources/static/js/plan-storage.js';

const storage = () => {
    const data = new Map();
    return {getItem: key => data.get(key) ?? null, setItem: (key, value) => data.set(key, value)};
};
const plan = {trip: {destination: 'jeju'}, days: []};

test('JSON으로 저장한 일정의 수정과 삭제를 유지하고 다른 저장소와 격리합니다', () => {
    const first = storage(), other = storage();
    const saved = savePlan(null, plan, first);
    assert.deepEqual(getPlan(saved.id, first).plan, plan);
    const changed = {...plan, trip: {destination: 'busan'}};
    savePlan(saved.id, changed, first);
    assert.equal(readPlans(first).length, 1);
    assert.deepEqual(getPlan(saved.id, first).plan, changed);
    assert.deepEqual(readPlans(other), []);
    deletePlan(saved.id, first);
    assert.deepEqual(readPlans(first), []);
});

test('손상된 JSON과 용량 부족 시 기존 데이터를 덮어쓰거나 성공으로 표시하지 않습니다', () => {
    assert.throws(() => readPlans({getItem: () => '{'}), /읽을 수/);
    assert.throws(() => readPlans({getItem: () => '{}'}), /형식/);
    const full = {getItem: () => '[]', setItem() { throw new Error('QuotaExceededError'); }};
    assert.throws(() => savePlan(null, plan, full), /저장하지 못/);
});
