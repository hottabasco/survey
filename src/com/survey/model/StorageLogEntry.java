package com.survey.model;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

public class StorageLogEntry implements Serializable {
	private static final long serialVersionUID = 1L;

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof StorageLogEntry that)) return false;
            return logId != null && logId.equals(that.logId);
        }
        
        @Override
        public int hashCode() {
            return java.util.Objects.hashCode(logId);
        }
    
	public static class OrgStat implements Serializable {
    		private static final long serialVersionUID = 1L;
		private String organisation;
		private int photoCount;
		private long fullSizeBytes;

		public OrgStat(String organisation, int photoCount, long fullSizeBytes) {
			this.organisation = organisation;
			this.photoCount = photoCount;
			this.fullSizeBytes = fullSizeBytes;
		}

		public String getOrganisation() {
			return organisation;
		}
		public int getPhotoCount() {
			return photoCount;
		}
		public long getFullSizeBytes() {
			return fullSizeBytes;
		}
		public String getFormattedSize() {
			return StorageLogEntry.formatBytes(fullSizeBytes);
		}
	}

	public static class FileStat implements Serializable {
		private static final long serialVersionUID = 1L;
		private String filename;
		private long bytes;

		public FileStat(String filename, long bytes) {
			this.filename = filename;
			this.bytes = bytes;
		}

		public String getFilename() {
			return filename;
		}
		public long getBytes() {
			return bytes;
		}
		public String getFormattedSize() {
			return StorageLogEntry.formatBytes(bytes);
		}
	}

	private Integer logId;
	private OffsetDateTime recordedAt;
	private int totalFileCount;
	private long fullDirBytes;
	private long thumbsDirBytes;
	private long totalPhotosBytes;
	private long partitionTotalBytes;
	private long partitionUsableBytes;
	private long partitionUsedBytes;
	private List < OrgStat > orgStats = new ArrayList < > ();
	private List < FileStat > topFiles = new ArrayList < > ();
	private int tomeeLogsFileCount;
	private long tomeeLogsDirBytes;
	private List < FileStat > topLogFiles = new ArrayList < > ();

	public static String formatBytes(long bytes) {
		if(bytes < 1024L) {
			return bytes + " B";
		}
		double kb = bytes / 1024.0;
		if(kb < 1024.0) {
			return String.format("%.1f KB", kb);
		}
		double mb = kb / 1024.0;
		if(mb < 1024.0) {
			return String.format("%.2f MB", mb);
		}
		double gb = mb / 1024.0;
		return String.format("%.2f GB", gb);
	}

	public String getFormattedFullDirSize() {
		return formatBytes(fullDirBytes);
	}
	public String getFormattedThumbsDirSize() {
		return formatBytes(thumbsDirBytes);
	}
	public String getFormattedTotalPhotosSize() {
		return formatBytes(totalPhotosBytes);
	}
	public String getFormattedPartitionTotal() {
		return formatBytes(partitionTotalBytes);
	}
	public String getFormattedPartitionUsable() {
		return formatBytes(partitionUsableBytes);
	}
	public String getFormattedPartitionUsed() {
		return formatBytes(partitionUsedBytes);
	}

	public double getDiskUsedPercent() {
		if(partitionTotalBytes <= 0) {
			return 0.0;
		}
		return Math.round(((double) partitionUsedBytes / partitionTotalBytes) * 1000.0) / 10.0;
	}

	public Integer getLogId() {
		return logId;
	}
	public void setLogId(Integer logId) {
		this.logId = logId;
	}

	public OffsetDateTime getRecordedAt() {
		return recordedAt;
	}
	public void setRecordedAt(OffsetDateTime recordedAt) {
		this.recordedAt = recordedAt;
	}

	public int getTotalFileCount() {
		return totalFileCount;
	}
	public void setTotalFileCount(int totalFileCount) {
		this.totalFileCount = totalFileCount;
	}

	public long getFullDirBytes() {
		return fullDirBytes;
	}
	public void setFullDirBytes(long fullDirBytes) {
		this.fullDirBytes = fullDirBytes;
	}

	public long getThumbsDirBytes() {
		return thumbsDirBytes;
	}
	public void setThumbsDirBytes(long thumbsDirBytes) {
		this.thumbsDirBytes = thumbsDirBytes;
	}

	public long getTotalPhotosBytes() {
		return totalPhotosBytes;
	}
	public void setTotalPhotosBytes(long totalPhotosBytes) {
		this.totalPhotosBytes = totalPhotosBytes;
	}

	public long getPartitionTotalBytes() {
		return partitionTotalBytes;
	}
	public void setPartitionTotalBytes(long partitionTotalBytes) {
		this.partitionTotalBytes = partitionTotalBytes;
	}

	public long getPartitionUsableBytes() {
		return partitionUsableBytes;
	}
	public void setPartitionUsableBytes(long partitionUsableBytes) {
		this.partitionUsableBytes = partitionUsableBytes;
	}

	public long getPartitionUsedBytes() {
		return partitionUsedBytes;
	}
	public void setPartitionUsedBytes(long partitionUsedBytes) {
		this.partitionUsedBytes = partitionUsedBytes;
	}

	public List < OrgStat > getOrgStats() {
		return orgStats;
	}
	public void setOrgStats(List < OrgStat > orgStats) {
		this.orgStats = orgStats;
	}

	public List < FileStat > getTopFiles() {
		return topFiles;
	}
	public void setTopFiles(List < FileStat > topFiles) {
		this.topFiles = topFiles;
	}

	public String getFormattedTomeeLogsDirSize() {
		return formatBytes(tomeeLogsDirBytes);
	}

	public int getTomeeLogsFileCount() {
		return tomeeLogsFileCount;
	}

	public void setTomeeLogsFileCount(int tomeeLogsFileCount) {
		this.tomeeLogsFileCount = tomeeLogsFileCount;
	}

	public long getTomeeLogsDirBytes() {
		return tomeeLogsDirBytes;
	}

	public void setTomeeLogsDirBytes(long tomeeLogsDirBytes) {
		this.tomeeLogsDirBytes = tomeeLogsDirBytes;
	}

	public List < FileStat > getTopLogFiles() {
		return topLogFiles;
	}

	public void setTopLogFiles(List < FileStat > topLogFiles) {
		this.topLogFiles = topLogFiles;
	}

}
