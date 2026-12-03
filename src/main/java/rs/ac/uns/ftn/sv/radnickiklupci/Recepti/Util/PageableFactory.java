package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PageableFactory {
	private static final int MAX_PAGE_SIZE = 100;

	private PageableFactory() {}

	public static Pageable of(int page, int size, String sort, String direction) {
		int safePage = Math.max(page, 0);
		int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
		String property = "id".equalsIgnoreCase(sort) ? "id" : "name";
		Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction)
				? Sort.Direction.DESC
				: Sort.Direction.ASC;
		return PageRequest.of(safePage, safeSize, Sort.by(sortDirection, property));
	}
}
