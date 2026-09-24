-- AI-generated portraits for the fictional demo speakers. Preserve any custom avatar.
update speaker
set avatar_url = '/images/speakers/' || github_username || '.jpg'
where avatar_url is null
  and email = github_username || '@example.com'
  and github_username in (
      'maren-albrecht',
      'tomas-ferreira',
      'priya-raman',
      'jonas-devries',
      'aiko-tanaka',
      'sofia-marin',
      'kwame-mensah',
      'lena-kowalski',
      'daniel-okafor',
      'ines-carvalho',
      'ravi-iyer',
      'hannah-berg',
      'mateo-rossi',
      'yuki-sato',
      'emma-lindqvist',
      'noah-becker'
  );
