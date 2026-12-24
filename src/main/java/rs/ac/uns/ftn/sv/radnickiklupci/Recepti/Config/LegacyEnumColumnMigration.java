package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Older development databases were created while Hibernate mapped enum fields to native H2
 * ENUM columns. H2 does not widen those columns when new enum constants are added, so values
 * such as CATEGORY_REQUEST_RESOLVED or ACCEPTED would be rejected. This migrates the legacy
 * columns to VARCHAR on startup, preserving existing rows.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class LegacyEnumColumnMigration implements CommandLineRunner {
	private static final Logger log = LoggerFactory.getLogger(LegacyEnumColumnMigration.class);

	private final JdbcTemplate jdbcTemplate;

	public LegacyEnumColumnMigration(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	@Override
	public void run(String... args) {
		migrateEnumColumn("USER_NOTIFICATIONS", "TYPE", 50);
		migrateEnumColumn("INGREDIENT_CATEGORY_REQUESTS", "STATUS", 255);
		migrateEnumColumn("CONTENT_REPORTS", "TARGET_TYPE", 20);
		migrateEnumColumn("CONTENT_REPORTS", "STATUS", 20);
		migrateEnumColumn("RECIPE_TYPES", "KIND", 255);
	}

	private void migrateEnumColumn(String table, String column, int length) {
		Integer legacyColumns = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS "
						+ "WHERE TABLE_NAME = ? AND COLUMN_NAME = ? AND DATA_TYPE = 'ENUM'",
				Integer.class,
				table,
				column);

		if (legacyColumns != null && legacyColumns > 0) {
			jdbcTemplate.execute(
					"ALTER TABLE " + table + " ALTER COLUMN " + column
							+ " SET DATA TYPE VARCHAR(" + length + ")");
			log.info("Migrated legacy ENUM column {}.{} to VARCHAR({}).", table, column, length);
		}
	}
}
