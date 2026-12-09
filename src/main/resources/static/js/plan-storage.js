// 일정은 현재 브라우저에 JSON으로 저장합니다. 서버 재배포와 무관하게 유지됩니다.
const KEY = 'travelplanner.saved-plans.v1';

export function readPlans(storage = localStorage) {
    let records;
    try { records = JSON.parse(storage.getItem(KEY) ?? '[]'); }
    catch { throw new Error('저장된 일정을 읽을 수 없습니다. 브라우저 저장 공간을 확인하세요.'); }
    if (!Array.isArray(records) || records.some(item => !item?.id || !item.plan?.trip || !Array.isArray(item.plan.days))) {
        throw new Error('저장된 일정의 JSON 형식이 올바르지 않습니다.');
    }
    return records;
}

export function getPlan(id, storage = localStorage) {
    const record = readPlans(storage).find(item => item.id === id);
    if (!record) throw new Error('저장한 일정을 찾을 수 없습니다.');
    return record;
}

export function savePlan(id, plan, storage = localStorage) {
    const records = readPlans(storage);
    // 브라우저 데이터를 지웠는데 세션에 이전 ID가 남은 경우 새 일정으로 저장합니다.
    const record = {id: id && records.some(item => item.id === id) ? id : crypto.randomUUID(),
        plan, updatedAt: new Date().toISOString()};
    const next = [record, ...records.filter(item => item.id !== record.id)];
    persist(next, storage);
    return record;
}

export function deletePlan(id, storage = localStorage) {
    persist(readPlans(storage).filter(item => item.id !== id), storage);
}

function persist(records, storage) {
    try { storage.setItem(KEY, JSON.stringify(records)); }
    catch { throw new Error('일정을 저장하지 못했습니다. 브라우저 저장 공간과 접근 권한을 확인하세요.'); }
}
