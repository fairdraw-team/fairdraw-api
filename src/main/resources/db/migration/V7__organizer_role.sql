-- V7: 주최자 역할 추가
-- 주최자 키를 입력한 계정만 role이 'organizer'가 되고, 그 계정만 공연을 만들 수 있다

-- role 칸에 걸린 기존 검사(user, admin만 허용)를 이름에 상관없이 찾아서 지움
do $$
declare
  c record;
begin
  for c in
    select conname
    from pg_constraint
    where conrelid = 'profiles'::regclass
      and contype = 'c'
      and pg_get_constraintdef(oid) ilike '%role%'
  loop
    execute format('alter table profiles drop constraint %I', c.conname);
  end loop;
end $$;

-- organizer를 넣은 새 검사
alter table profiles add constraint profiles_role_check
  check (role in ('user', 'organizer', 'admin'));
