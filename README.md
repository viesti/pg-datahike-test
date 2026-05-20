# Testing Datahike PostgreSQL support

Few tests for the Datahike PostgreSQL support: https://github.com/replikativ/pg-datahike

## Import a dump

After running a pg-datahike server, pick up a SQL dump and try importing it.

I used the chinook dump mentioned in pg-datahike readme: https://github.com/lerocha/chinook-database/releases

Then import it with

```shell
psql postgresql://localhost:5551/datahike -f Chinook_PostgreSql.sql
```

The dump will create a new database, yo which you can connect with

```shell
psql postgresql://localhost:5551/chinook
```

## Metabase

Run metabase via

```shell
docker run -d -p 3000:3000 --name metabase metabase/metabase
```

Then configure in it the pg-datahike connection.

In OSX, use `host.docker.internal` for the hostname, for the process inside the VM where docker run, to connect to the pg-datahike instance running on the OSX host.

![metabase-connection.png](metabase-connection.png)
