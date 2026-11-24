# Deploying VegaCon

The public VegaCon site runs on [Railway](https://railway.com) from the `Dockerfile` and `railway.json` in this repo. The image turns on the `prod` profile. That profile serves the templates the build compiled, listens on Railway's `PORT`, stops sending telemetry to a local Grafana, and puts the sample data back every night at 4 AM Eastern.

## Set it up on Railway

1. Create a project with a PostgreSQL database and a service from this GitHub repo. Railway finds `railway.json` and builds the `Dockerfile`.
2. Give the service these variables. The `${{...}}` parts are Railway references to the database service, here named `Postgres`:

   ```text
   SPRING_DATASOURCE_URL=jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}
   SPRING_DATASOURCE_USERNAME=${{Postgres.PGUSER}}
   SPRING_DATASOURCE_PASSWORD=${{Postgres.PGPASSWORD}}
   OPENAI_API_KEY=your key
   ```

3. Deploy. Flyway creates the tables and the app loads the sample data on the first start.
4. Add your domain under the service's Networking settings.

Railway checks `/` before it switches traffic to a new deploy.

The chat answers at most 5 questions per visitor per hour and 50 a day in total. Change them under `vegacon.ask`. Set a spending cap on the OpenAI key too.

## Run the image yourself

```bash
docker build -t vegacon .
docker run --rm -p 8099:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/vegacon \
  -e SPRING_DATASOURCE_USERNAME=vegacon \
  -e SPRING_DATASOURCE_PASSWORD=vegacon \
  vegacon
```

Then open [localhost:8099](http://localhost:8099). Use the port Docker gave the local Postgres (`docker port vegacon-postgres-1 5432`).

The course doesn't cover any of this. It's here for the live site.
